package babel.biblioteca.client.sodiumcompat.mixin;

import babel.biblioteca.client.sodiumcompat.SodiumBridge;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;

/** Sodium 0.9.4 for 26.4 passes the water-mask flag after the OIT stage. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.DefaultChunkRenderer", remap = false)
public abstract class RendererWaterMaskDrawMixin {
    @WrapMethod(method = "render")
    private void biblioteca$images(@Coerce Object matrices, @Coerce Object lists, @Coerce Object terrainPass,
            @Coerce Object camera, @Coerce Object fog, boolean indexed, @Coerce Object renderPass,
            @Coerce Object uniformData, @Coerce Object sectionTimeInfo, @Coerce Object oitStage, boolean hasWaterMask,
            Operation<Void> original) {
        SodiumBridge.draw(camera, shifted -> original.call(matrices, lists, terrainPass, shifted, fog, indexed,
                renderPass, uniformData, sectionTimeInfo, oitStage, hasWaterMask));
    }
}
