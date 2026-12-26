package babel.biblioteca.mixin;

import babel.biblioteca.Compat;

import babel.biblioteca.LoopingRegistry;
import babel.biblioteca.SeamPositions;
import net.minecraft.world.entity.Entity;
//? if >=26.3 {
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.PositionStep;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.core.PositionAndRotation;
//?} else {
/*
*///?}
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

/**
 * Interpolates remote entities across the seam instead of through the world.
 *
 * <p>A movement packet names an absolute row, and the server writes it in the stored period: an
 * entity that walks from y = 319.9 to y = 320.0 is reported at y = -64.0 after the fold. The
 * client, however, is still rendering that entity near y = 319.9. Every consumer of such a target
 * therefore has to pick the copy of the target nearest the entity's current row, or it compares,
 * interpolates or teleports across a whole world height:
 *
 * <ul>
 *   <li>{@code ClientPacketListener} treats the 384 block gap as "too big to interpolate" and
 *       snaps;</li>
 *   <li>the interpolation handler would still be handed the far copy and would walk the entity
 *       through the world during its interpolation steps, including along a stepped path whose
 *       steps straddle the seam.</li>
 * </ul>
 *
 * <p>Both are fixed here, at the two places every path funnels through: the interpolation target
 * itself and the previous-position fields the renderer interpolates from. Snapping the previous
 * position to the copy nearest the current one is what makes a teleport packet across the seam look
 * like the one block step it actually is.
 */
@Mixin(Entity.class)
public abstract class EntityInterpolationYLoopMixin {


    @Shadow public abstract Vec3 position();

    //? if >=26.3 {
    @Shadow @Final protected InterpolationHandler interpolationHandler;
    //?}

    /**
     * Chooses the copy of an interpolation target nearest the entity, so the interpolation runs
     * over one ring step rather than a whole world height.
     *
     * <p>A stepped path is unwrapped step by step, not shifted as a whole. The server buffers the
     * positions of the last few ticks and sends them together, so one path can hold rows on both
     * sides of the seam; shifting all of them by the end's period would move the earlier steps a
     * whole world height away from the entity and the interpolation would sweep through the world
     * before arriving. Each step is instead placed on the copy nearest the step before it, which
     * keeps the path continuous across the boundary and leaves a path away from the seam untouched.
     */
//? if >=26.3 {
    @ModifyVariable(
            method = "moveOrInterpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private PositionPath biblioteca$foldInterpolationPath(PositionPath path) {
        Level level = Compat.level((Entity) (Object) this);
        if (path == null || level == null || !LoopingRegistry.isLooping(level)) return path;

        int period = Compat.height(level);
        if (period <= 0) return path;

        double currentY = this.position().y;
        // A new packet may append steps while the previous path is still buffered in another
        // period. Continue in that path's frame; choosing the already-folded entity row here
        // would put a whole-period jump between the two batches.
        boolean continuePath = this.interpolationHandler.hasActiveInterpolation();
        //? if >=26.4 {
        /*// Vanilla discards queued steps and starts at the entity for an immediate path.
        if (path instanceof PositionPath.Stepped stepped && stepped.startImmediately()) continuePath = false;
        *///?}
        if (continuePath) {
            PositionAndRotation target = this.interpolationHandler.target();
            if (target != null) currentY = target.position().y;
        }

        return switch (path) {
            case PositionPath.Linear linear -> {
                Vec3 end = linear.endPosition();
                double folded = SeamPositions.foldToward(end.y, currentY, period);
                yield folded == end.y ? path : PositionPath.of(new Vec3(end.x, folded, end.z));
            }
            case PositionPath.Stepped stepped -> {
                double reference = currentY;
                boolean moved = false;
                List<PositionStep> steps = new ArrayList<>(stepped.steps().size());
                for (PositionStep step : stepped.steps()) {
                    Vec3 point = step.position();
                    double folded = SeamPositions.foldToward(point.y, reference, period);
                    moved |= folded != point.y;
                    steps.add(new PositionStep(new Vec3(point.x, folded, point.z), step.tickOffset()));
                    reference = folded;
                }

                Vec3 end = stepped.endPosition();
                double foldedEnd = SeamPositions.foldToward(end.y, reference, period);
                moved |= foldedEnd != end.y;
                //? if >=26.4 {
                /*yield moved ? new PositionPath.Stepped(new Vec3(end.x, foldedEnd, end.z), steps, stepped.startImmediately()) : path;
                *///?} else {
                yield moved ? new PositionPath.Stepped(new Vec3(end.x, foldedEnd, end.z), steps) : path;
                //?}
            }
        };
    }


//?} else {
/*//? if >=1.21.5 {
    @ModifyVariable(method = "moveOrInterpolateTo(Lnet/minecraft/world/phys/Vec3;FF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Vec3 biblioteca$foldInterpolationTarget(Vec3 target) {
        Level level = Compat.level((Entity) (Object) this);
        return level != null && LoopingRegistry.isLooping(level)
                ? SeamPositions.foldToward(level, target, this.position().y) : target;
    }
//?} else if >=1.20.2 {
    @ModifyVariable(method = "lerpPositionAndRotationStep(IDDDDD)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double biblioteca$foldInterpolationStep(double y) {
        Level level = Compat.level((Entity) (Object) this);
        return level != null && LoopingRegistry.isLooping(level)
                ? SeamPositions.foldForDistance(level, y, this.position().y) : y;
    }
//?}
*///?}

    /**
     * The previous position a packet supplies is an absolute row as well. Moving it to the copy
     * nearest the committed position keeps {@code Mth.lerp(partialTick, yOld, getY())} continuous
     * when the packet crossed the seam; without this the renderer sweeps a whole world height in
     * one tick.
     */
//? if >=1.21.2 {
    @ModifyVariable(
            method = "setOldPosAndRot(Lnet/minecraft/world/phys/Vec3;FF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Vec3 biblioteca$foldOldPosition(Vec3 oldPosition) {
        Level level = Compat.level((Entity) (Object) this);
        if (oldPosition == null || level == null || !LoopingRegistry.isLooping(level)) return oldPosition;

        return SeamPositions.foldToward(level, oldPosition, this.position().y);
    }

//?} else {
/*
*///?}
}
