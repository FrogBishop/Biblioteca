# Multi-version implementation

`main` is permanently archived as the historical single-version Minecraft 26.3 Fabric branch.
`multiversion` contains the adaptation
of `main` commit `603f9a7` (1.0.0) to all 37 formal-release nodes in `settings.gradle.kts`,
plus the exact Fabric 20w14infinite snapshot target.
The feature and validation audit is in [PARITY.md](PARITY.md).

## Loader scope

Version 1.0.4 includes all 23 configured NeoForge release targets from 1.20.1 through 26.3.
The 1.0.5 release extends both loaders through 26.4.1 and has 25 NeoForge targets.
See [NEOFORGE_COMPATIBILITY.md](NEOFORGE_COMPATIBILITY.md) for the complete pins and toolchains.
The common code is exported from the corresponding Fabric/Stonecutter node; loader adapters remain
under `platforms/neoforge/src/` and never enter a Fabric artifact.

The transport eras are SimpleChannel through 1.20.3, native reader/writer payloads in 1.20.4,
StreamCodec with a co-registered handler through 1.21.6, then separate client handler registration.
The original 1.20.1 NeoForge still uses Forge-named APIs and SRG production members. Its release
JARs are reobfuscated, and validation records their normal development remaps separately. Concrete
world/player/block-state/mob hooks cover interface operations unsupported by its original Mixin.
Both full and no-render JARs carry their required nested libraries and native metadata.

NeoForge recompilation can change lambda names and introduce overloads. The per-project
`mixin-targets.json` files select verified native methods; access transformers match the shared
renderer's required access. Keep injection counts strict and exercise both physical sides.

Supported loaders are **Fabric and NeoForge**. The **Forge compatibility plan has been
cancelled**; a Forge port is outside the project's development scope. NeoForge maintenance
and ports to additional Minecraft versions will continue. Only the configured and verified
targets listed in [README.md](README.md) are currently supported.

## Distribution model

Every node has a full renderer and a matching no-render JAR. The old broad groups were removed:
even releases in one visual era change method descriptors, mapping IDs, buffer types and uniform
layouts. Exact artifacts avoid declaring compatibility that the compiled bytecode does not have.

`./gradlew build` builds all nodes and collects 72 Fabric deliverables in `build/distributions/`.
`SC_VERSIONS` selects a smaller configured set; 26.3 is always added as the active source node.
To build only one selected node, use its qualified task, for example `:1.21.8:build`.
The former `SC_ALL` switch and `build/grouped` directory are no longer used.

| Releases | Output Java | Mapping/runtime |
|---|---|---|
| 20w14infinite | 17 | Mojang development names; exact normalized predicate; four bundled old API modules |
| 1.16.5–1.20.4 | 17 | Mojang development names; intermediary release JAR/refmap |
| 1.20.5–1.21.11 | 21 | Mojang development names; intermediary release JAR/refmap |
| 26.1–26.3 | 25 | Official unobfuscated classes |

All source edits belong in `src/main/java`. Stonecutter conditionals describe structural API
differences; exact string replacements handle a few renames. Replacements are bidirectional,
so use complete class names rather than broad package prefixes. Client Mixin selection in
`build.gradle.kts` controls both compilation and the generated config; the checked-in empty
client list is a template. All generated configs require their injections (`defaultRequire: 1`).

## Infinity snapshot boundary

The snapshot predates ResourceKey and modern serialization codecs. `InfiniteDimensionKey` stores
its stable registry identifier; shared code obtains it through `Compat.dimension`. Snapshot NBT
read/write preserves the per-dimension attributes and skips malformed entries without losing valid
ones. Book dimensions keep their native `_generated:<number>` identity.

Use explicit conditionals for types that cannot be reversed uniquely. In particular, a broad
MutableComponent/Component string replacement also rewrites ordinary Component uses in reverse;
the snapshot helper return types use conditional declarations instead.

The snapshot integrated server overrides `loadLevel` without calling the base implementation.
`InfiniteIntegratedServerMixin` invokes the common `LoopingServer` initialization hook there.
Dedicated servers retain the base hook. Snapshot networking uses the older registry API and explicit
join/disconnect hooks. Its UI uses strings and pre-PoseStack screen rendering.

The full implementation and reproduction commands are in [INFINITE_COMPATIBILITY.md](INFINITE_COMPATIBILITY.md).

## Rendering generations

### Fixed-function OpenGL: 20w14infinite and 1.16.5

`FixedTerrainBackend` preserves native material setup, pose transforms and source VBOs. Opaque
copies use native quad draws; alpha copies share a globally ordered triangle-index stream. The
additional index buffer is the mod's only GPU allocation, and array/element bindings are restored.
`BufferedVertexYLoopMixin` captures centres from the actual upload before the CPU bytes are released.

The optional Sodium 0.2 bridge on 1.16.5 uses a separate Mixin configuration and compile-only
dependency. Once Sodium initializes its renderer, `FixedTerrainYLoopMixin` yields the terrain
entry point. Periodic source discovery feeds native rebuild queues, and a draw iterator supplies
each copy's model origin to Sodium's Multidraw or Oneshot backend within one material pass.
The source GPU allocations remain Sodium's property. Face culling uses each displayed copy's
camera-relative bounds. Transparency retains Sodium's section ordering and native mesh handling.
Cloned boundary sections read canonical blocks/light while preserving their original snapshot
array coordinates; invalidation also removes the opposite boundary's cached alias. The bridge
is omitted from other Minecraft targets, NeoForge targets and no-render artifacts.

### Shader OpenGL: 1.17–1.21.4

`ClassicTerrainYLoopMixin` keeps native layer/shader setup and submits each visible opaque copy
within that pass. `LegacySectionBufferMixin` marks alpha VBOs; `LegacyVertexBufferMixin` captures
quad centres before the CPU vertex data is released. `ClassicTerrainBackend` creates an ordered
alpha stream with independent indices for every displayed copy and restores each source VAO's
element-buffer binding afterward. It never replays a whole pass for every world period.

Before 1.19, vertex uploads use `BufferBuilder` and an explicit VAO/format setup; later releases
use `RenderedBuffer`. Before 1.20.2, `LegacyTerrainVisibilityMixin` extends the native
`RenderChunkInfo` list used by both compilation and drawing. Access wideners expose its exact
constructor, including 1.16's outer instance. The 1.20.2 refactor moves visibility to
`SectionOcclusionGraph` and renames the dispatcher and section types.

1.20.4 includes a PoseStack argument in `renderSectionLayer`. 1.20.5 removes it. 1.21 changes
`BufferBuilder.RenderedBuffer` to `MeshData`; 1.21.2 replaces the integer index-buffer ID with a
GPU buffer object and renames the shader offset uniform. The hook captures the actual Uniform
local, so it does not guess shader fields across releases.

### Blaze3D GPU draw records: 1.21.5–26.2

1.21.5 still opens a pass per material layer. `GpuLayerTerrainYLoopMixin` replaces its draw list
before the pass opens; its native uploader receives camera-relative `ModelOffset` values.

1.21.6–1.21.10 use `prepareChunkRenders` and `ChunkSectionsToRender`, with per-copy relative
`DynamicTransforms` slices. 1.21.11 changes these to absolute `ChunkSectionInfo` uniforms and an
explicit atlas. `GpuTerrainYLoopMixin` handles both forms and compensates for the native reversal
of the translucent list.

26.1–26.2 use shared Uber vertex/index allocations. The adapter retains base vertices and index
offsets, reads allocations under the dispatcher lock, and preserves 26.1's required upload step.
One translucent group keeps global order across different underlying allocations. 26.2 moves
IndexType and changes the pipeline's vertex-format accessor.

`GpuTerrainDraws` materializes the native draw records and is exercised by the matrix checks.
Only additional index storage is owned by Biblioteca; command-encoder writes order updates
against queued draws. Original vertex buffers remain Minecraft's responsibility.

### RenderPearl and optional OIT on 26.3–26.4.1

The port uses the main branch's source-state capture, periodic draw groups and ordered
`LoopingTranslucency` implementation. Direct and indirect submission consume the same order.
Sorted indices use a rotating, fenced buffer set. The access widener exposes the vanilla private
draw-group type/constructor needed to retain its native bindings and execution path.

From 26.4 each periodic section also carries the source mesh's buffer-start and baked-buffer offsets.
Cloud rendering receives a Blaze3D pipeline. The sky renderer now checks whether the camera
is below the world for its horizon occluder. A looping world skips that floor transition while
retaining the dimension attribute and underwater sky settings. Item frames share the hanging-entity box update, and mob look
targets pass through `StandardLookControl`. On NeoForge, positional sound setup runs in
`playWithoutEvent` after the sound event selects the instance. NeoForge adopted this change
during the 26.3 series. The 26.3 adapter accepts both playback methods and requires exactly
one initial position read across them, covering 26.3.0.98 and 26.3.0.119 with the same JAR.

The vanilla Improved Transparency option remains under player control. Sorted transparency is
available when it is off or unsupported; newer GPUs that support OIT are recommended to enable
it for better performance. Earlier Minecraft versions use the sorted path without a new OIT option.

### Shared rendering rules

- `LegacyTerrainVisibilityMixin` / `SectionOcclusionGraphLoopMixin` complete the visible source list by checking every eligible
  periodic image. This handles far-side source sections without relying on vanilla's vertical BFS.
- `PeriodicTerrainPlan` computes visible copies and merges independent per-copy quad orders
  globally. 16-bit and 32-bit index streams can coexist without changing source mesh data.
- `QuadCenters` adapts packed floats, Vector3f arrays and CompactVectorArray. The latter's
  `getZ()` returns Y in 1.21.9–26.1.2; the adapter uses the correct vector getter instead.
- Render snapshots use canonical boundary neighbours. Before 1.18, `RenderChunkRegion` fills
  padded arrays: sampling folds while array indices keep the original frame. From 1.18 through
  1.21.5 the snapshot is a column (`RenderChunk`); afterward it is a 3×3×3 section region. Edge block changes invalidate
  the source mesh on the other side as well.
- Entities and ordinary block entities appear at their nearest periodic row. Distance checks
  happen before extraction and are adapted too. Beacon rendering uses the scanned beam height,
  never the vanilla 1024/2048-block stretch, with at most nine visible-range copies.
- Clouds share one native mesh across bounded periodic draws. The lower sky disc is suppressed through the active level's
  horizon query. Void fog is suppressed only when `no_void_fog` is true.
- Rain/snow ranges are sliced at the boundary. Sampling stays in source coordinates, geometry
  moves by whole periods. The native animation and graphics path remain in use. Impact generation
  moves between LevelRenderer, WeatherEffectRenderer and ClientLevel across releases; all three
  use the shared periodic impact implementation and their native density/timing options.

## Gameplay and client API boundaries

| Change | Adapter |
|---|---|
| Fixed height constants in 1.16.5 → level-height API in 1.17 | `Compat` uses floor zero/build height on 1.16; guarded constant hooks cover plants, trees, falling blocks and beacon bases |
| SavedData constructor/load → function loaders → factories | Same codec and four attributes, using each release's real storage callbacks |
| Collision streams before 1.18 | Preserve caller predicates and read loaded collision chunks through the periodic level |
| LayerLightEngine graph before 1.20 | Fold neighbor nodes and choose the ring direction for opacity/shape propagation |
| Chunk light broadcast through 1.19.4 / direct watcher selection from 1.20 | Adapt the native light packet's border-only flag so every watching client receives server-authoritative periodic light, including restoration after looping is disabled |
| Classic world options through 1.19.3 / tabs from 1.19.4 | The classic attribute button sits beside Bonus Chest; 1.16.5 follows `setDisplayOptions`, later classic versions follow `setWorldGenSettingsVisible`. Tabbed versions append a row to More's native grid. |
| Screen backgrounds through 1.20.1 / automatic backgrounds from 1.20.2 | Older dimension settings screens call `renderBackground` before drawing widgets; later screens use the native background pass |
| Old server distributions strip client-only helper methods | Explicit UTF read bounds and typed beacon accessors; runtime API linkage checks cover common bytecode |
| 1.16.5–1.20.4 channel networking → 1.20.5 custom payload codecs | Shared four-field payload, version-specific registration/transport |
| SavedData.Factory → SavedDataType → namespaced storage | One codec, native factory and storage calls per release |
| Inline 1.20.4 reach → canInteractWithBlock → isWithinBlockInteractionRange | Inline placement/breaking wrappers and Player reach hooks |
| Player packet handler split at 26.3 | Fold clampVertical input and same-tick first-good Y baselines |
| Beacon colours float[] → packed int at 1.21; BeaconBeamOwner at 1.21.5 | Typed section constructors and colour arithmetic, no reflection |
| NeighborUpdater Orientation at 1.21.2 | Separate exact callback signatures |
| Particle spawn owner moves at 1.21.9 | Fold before the native client range gate |
| Particle packet fields and source-entity sound signatures | Direct native constructors/methods for each release |
| Sky/fog, sound tick, subtitles and GUI extraction | Selected exact methods/descriptors; strict injection checks |
| Added 26.3 plant height guards | Explicit hooks on 26.3; older code uses folded level access |
| Entity interpolation before 1.20.2 / through 1.21.4 / through 26.2 / 26.3 | Fold the old living target, then legacy steps; rechoose handler targets, then unwrap linear/stepped paths and join queued packets in one frame |
| Explosion class split at 1.21.2; vector origins at 1.21.9 | Periodic exposure boxes with scalar or vector knockback origin hooks |
| Entity reach in 1.20.4 / 1.20.5 / 1.21.11 | Inline packet check, canInteractWithEntity, then isWithinEntityInteractionRange plus AttackRange |
| Relative entity interaction packets before 26.1 | Fold the client hit before subtracting the target position; newer Player.interactOn receives an absolute point |
| Block-hit fractional validation from 1.18.2 | Fold the compared click location where the check exists; earlier placement distance already uses the periodic Entity distance path |
| AABB entity reach from 1.19.4 through 1.20.4 | Wrap the inline box distance; earlier releases use the shared Entity distance hooks |
| Subtitle audibility gate from 1.20.3 | Fold this gate where present; earlier subtitles receive events already gated by the periodic sound engine |
| Ground surface helper extracted at 1.21.9 | Bounded ring scan in the older createPath body or newer findSurfacePosition helper |
| Attachment base at 1.21; ItemFrame box overrides | Normalize box/anchor after native recalculation on the class that owns it |
| Decoration pop box at 1.21.10; section support scan at 26.3 | Read collision/support rows through Level and preserve native overlap/border rules |
| Sapling bone-meal height guard at 26.1 | Remove this guard where present; TreeFeature height hooks apply on every node |

The three boolean attributes, three sky-light modes, GUI labels, snapshots and client reset semantics
match main 1.0.0. Old disabled-sky entries migrate through the shared save codec. Movement statistics are registered on every node. The server/client initializer
and regression checks are run through Fabric in the validation matrix.

## 1.0.0 gameplay and settings adapters

| Releases / API boundary | Implementation |
|---|---|
| Through 1.18.2: `WorldGenSettingsComponent.makeSettings`; 1.19–1.19.2: context `worldGenSettings`; 1.19.3: selected/data-pack dimensions; 1.19.4+: `getUiState` | `CreateWorldDimensions` reads the same current valid settings used by world creation. `DimensionConfigModel` owns ID-keyed drafts, ordering, three-state sky choices and filtering on apply. |
| GUI rendering before 1.20 / 1.20+ / 26.1+ | Native PoseStack, GuiGraphics and extraction APIs. Deferred tooltips start in 1.21.6. The pre-26.3 bounded list scrolls with the wheel and arrow buttons; 26.3 retains main's native container list. |
| Boolean sky flag to mode enum | `sky_light_mode` stores disabled/looping/hybrid. Legacy `no_sky_light` values migrate; explicit new modes win. The command is only `sky_light`, with native literal completion. |
| Light graph through 1.19.4 / light queues from 1.20 | Separate native solvers share periodic queries, storage, packet layers and notification rules. The legacy graph uses inverse levels and must seed through `checkEdge` to publish pending work. |
| Native cached sky-source heights from 1.20 | Modern sources reuse the native cache; old engines scan bounded columns and coalesce changes by column. Both add the bottom/top edge for full-loop exposure and preserve native exposure in hybrid mode. |
| Lighting shapes/opacity simplified in 1.21.2; ChunkPos record in 26.1; renderer invalidation moves in 26.2 | Explicit helper/signature branches preserve the inclusive maximum and the native lighting/render thread lifecycle. |
| Leash physics before 1.21 / 1.21–1.21.5 / 1.21.6+ | Inline PathfinderMob spring/following and restriction positions; shared legacy spring; then Wrench attachment forces and center distance. |
| Leash renderer owner before 1.21 / 1.21+; render states from 1.21.2 | MobRenderer then EntityRenderer use periodic vertical differences. Single render states through 1.21.5 and list states afterward fold leash endpoints. |
| Old scalar fireball constructors / later vector constructors | Target/origin coordinates are corrected before normalization, independent of constructor shape. Other ranged attacks correct raw displacement before native ballistic lift. |
| Snowballs before 1.21.2 / 1.21.2–1.21.11 / 26.1–26.2 / 26.3 | Inline muzzle lookup; intermediary synthetic `method_63010`; static official callback; then instance callback. Synthetic method selectors carry no guessed named mapping. |
| Projectile hit margin from 1.17; multi-hit API from 1.21.11; extra projection flag in 26.3 | Exact overload descriptors fold candidate boxes. Owner-stream checks from 1.21.9 retain pickability/passenger filtering; older owner checks already use the periodic entity query. |
| Gaze before 1.21.2 / 1.21.2–1.21.3 / 1.21.4+ | Enderman eye lookup, generalized supplier samples, then scalar height arrays. Breeze exists from 1.20.3. Direct look targets and homing choose nearby coordinates. |
| Walk support before 1.17 / through 1.20.4 / 1.20.5+ | Fixed-floor constant/slice adapters, old combined evaluator methods, then split PathfindingContext methods. Support reads wrap and downward scans cover at most one period. |

All applicable injections remain required. Features with no native counterpart in an older game
are excluded explicitly; existing older paths are used where they already provide the behavior.
Reflection used by the validation fixtures is not used to discover production method names.

## Dependency and validation setup

The build enumerates 37 formal releases and the Fabric 20w14infinite snapshot explicitly.
The inventory follows Mojang's release metadata and the
[Fabric game-version catalog](https://meta.fabricmc.net/v2/versions/game).

Loom 1.19.7 uses Fabric Loader 0.20.1 for development. Remapped game versions use the
0.17.4+mixin.0.8.7 annotation processor to write intermediary refmaps. The 0.17.5 processor
added a quantifier to the pathfinding field selector on 1.16.5 and prevented the packaged mixin
from applying. The runtime uses the Mixin distribution supplied by the installed Loader.

Fabric API is pinned per node. Its umbrella ID is read from the actual bundle, since older
releases use `fabric`. Only directly used modules are compile dependencies; every nested module
is supplied to Loom as a runtime dependency. This avoids runtime remapping of the raw bundle and
lets normal development launches load the complete API. Validation checks module presence and
extracts the native libraries required by the renderer data tests.

## Resolved port gaps and remaining limits

The former missing vanilla renderer nodes, per-layer replay, unsorted repeated alpha, absent
preload controls, 1.20.4 reach gap and relaxed injection checks have implementation coverage
throughout the matrix. `PARITY.md` distinguishes source/injection/data validation from play testing.

These are shared limits of the reference behaviour, not completed integrations:

- Entity/block-entity and cloud copies are bounded to 65 per source, with separate client switches.
  Modern entity images have independent extraction states; block entities retain their source
  data and submit independent poses. Clouds share mesh/CloudInfo storage and allocate transforms
  through the native frame allocator. This does not create server-side objects or chunks.
- Voxy/far-LOD/replacement renderers bypass the vanilla extraction path. No bridge is supplied.
- Quad-centre sorting does not split intersecting polygons or solve cyclic overlap.
- Automated checks do not run a game world or verify driver-specific visuals/audio. Interactive
  regression scenarios and the tested scope are recorded separately in `PARITY.md`.
