# Changelog

## 1.0.5 — 2026-12-26

Stable release for 38 Fabric and 25 NeoForge targets. Each game/loader pair has complete and
no-render builds, for **126 exact-version JARs**.

- Add complete and no-render Fabric and NeoForge builds for Minecraft 26.4 and 26.4.1 on Java 25.
- Adapt operator commands to the serializable permission and argument types, preserve immediate
  and queued movement across the seam, and update the dimension settings screen and F3 overlay.
- Preserve terrain buffer offsets, cloud layers, beacon colours and the looping horizon on the
  updated renderer. Support the water-mask draw signature in Sodium 0.9.4 on both loaders.
- Update the Fabric build to Loader 0.20.1 and Loom 1.19.7. Both new targets use Fabric API
  0.170.1+26.4.1. Refresh the API pins for 1.20.1, 1.21.1, 1.21.11 and 26.1 through 26.3.
- Refresh the NeoForge build pins for Minecraft 1.21.1 (21.1.268), 26.1.2 (26.1.2.130),
  26.2 (26.2.0.95) and 26.3 (26.3.0.119). Existing loader minimums are preserved.
- Fix client startup on newer NeoForge 26.3 builds by locating the initial sound position
  in either version of the playback path. The same file also runs on 26.3.0.98.
- Restore the seam collision, neighbor update, reach and crossbow hooks skipped by the
  original Mixin implementation on NeoForge 1.20.2 and 1.20.3.
- Keep the legacy Fabric refmap writer on the compiler's annotation-processor path so the
  packaged 1.16.5 pathfinding hooks work with the newer Fabric Loader and Sodium.

For 26.4 and 26.4.1 use Java 25. The NeoForge builds were tested on 26.4.0.34-beta and
26.4.1.5-beta respectively. Install one matching Biblioteca variant per instance.
[NeoForge version table](https://github.com/FrogBishop/Biblioteca/blob/1.0.5/README.md#neoforge-versions) ·
[Sodium compatibility](https://github.com/FrogBishop/Biblioteca/blob/1.0.5/SODIUM_COMPATIBILITY.md)

## 1.0.4 — 2026-11-16

Stable release with **118 exact-version JARs**: 36 Fabric targets and 23 NeoForge targets,
each with complete and no-render editions. Fabric covers every supported release from
Minecraft 1.16.5 through 26.3 plus **20w14infinite**. NeoForge now covers every supported
release from **1.20.1 through 26.3**.

### New targets and installation

- Extend NeoForge to all configured Minecraft releases down to 1.20.1: 23 NeoForge targets with
  complete/no-render pairs. Adapt early channel
  and payload APIs, original NeoForge SRG packaging, extended reach, old interface limitations,
  renderer access and native method overloads. Keep exact Minecraft metadata on every artifact.
- Fix repeated whole-world camera sweeps after moving across the seam on 20w14infinite and
  1.16.5. Keep the legacy collision box beside the committed entity position and reset old-position
  fields in that same frame. Applies to client/server and complete/no-render builds; later versions
  retain their native position path.

- List all 43 native 20w14infinite Easter egg dimensions in the attributes UI, after the three
  vanilla dimensions. Preserve their exact original book strings in every language, sort by name,
  provide paging and full long-name tooltips, and save settings for unvisited dimensions without
  registering worlds or altering the secret passphrase.

- Add exact-version Fabric 20w14infinite complete/no-render builds on Java 17+, with four
  bundled legacy API modules and no obsolete API umbrella dependency. Adapt generated dimension
  identifiers, NBT persistence, networking, integrated-server initialization, native rendering,
  physics, and the pre-PoseStack settings UI. No-render builds omit video controls.
- Keep the snapshot's native falling-block timeout. NeoForge has no loader for 20w14infinite;
  existing NeoForge targets continue to use the shared code. See `INFINITE_COMPATIBILITY.md`.

Install one variant matching the exact Minecraft version and loader on both server and clients.
A no-render server can serve complete-build clients. Fabric release builds require Fabric API;
**20w14infinite bundles its four required API modules and needs no separate Fabric API download**.
NeoForge builds do not use Fabric API. Java requirements are **17** for the snapshot and
1.16.5–1.20.4, **21** for 1.20.5–1.21.11, and **25** for 26.1 and later.

### Cross-boundary fixes and rendering

- Preserve living campfire, portal and other billboard particles across camera crossings, including
  older vibration particles, without resetting their age or simulation state.
- Fix startup with Sodium 0.2.0+build.4 on Fabric 1.16.5. The living-particle injection now has
  sufficient priority to target Sodium's replacement billboard method while retaining its fast
  vertex path and periodic particle continuity.
- Extend optional Sodium integration across supported Fabric and NeoForge versions: periodic
  terrain visibility/drawing, boundary block/light/biome snapshots, cache invalidation and native
  cloud layers. Retain native buffers and transparency indices. Cover optimized particle callbacks
  and fix the 1.16.5 chest double offset and newer first-person render-state null case.
- Require Sodium 0.9.3-beta.1 or newer only when installed on NeoForge 26.3. Record the exact
  tested releases and separate loading from graphical coverage in `SODIUM_COMPATIBILITY.md`.
- Retain the native 600-tick falling-block timeout in both looping and ordinary dimensions,
  including item drops after expiry. Boundary crossings preserve age and real landing behavior.
- Translate physical movement history, swept paths and known-speed baselines together at the seam.
  Preserve signed distances above half or multiple world heights; also fix item, TNT and mob paths
  that previously included a synthetic whole-world segment.
- Dispatch game events across the Y seam, retaining native vibration distance, travel time, wool
  occlusion and once-per-registry delivery in short worlds.
- Add F3 diagnostics, `/biblioteca diagnostics`, Y-section exports and an interactive light viewer.
- Filter periodic entity intersections before expensive caller predicates while retaining the
  storage coverage needed by displaced or oversized hitboxes.
- Add bounded visual entity/block-entity copies and distant first-person player copies, with
  independent render states/poses and per-image shadow/name distance. Extended pick rays can hit
  the next displayed image of a logical entity.
- Restore multiple cloud layers using shared geometry and independent native draw transforms,
  including fancy/flat clouds and the 26.3 OIT path. Video Settings has separate entity/cloud switches.
- Keep crystal/guardian beams and fishing lines short across the seam without rewriting canonical
  entity metadata. Add independent-observer packet serialization and effect-recipient regressions.
- Omit the seam preload, entity-copy and cloud-layer controls from Video Settings in no-render
  builds. The complete builds retain all three rendering controls.

### Upgrade and compatibility notes

Existing terrain, saved dimension settings and sky-light modes are preserved. Falling blocks
still follow the native 600-tick timeout, and ender-pearl drag and lifetime are unchanged.
Entity copies are visual images of one logical entity; they do not create extra mobs or drops.
The snapshot's 43 Easter egg names remain their original book strings in every language.

Sodium is optional; use the exact tested combinations in
[SODIUM_COMPATIBILITY.md](SODIUM_COMPATIBILITY.md). Use Java 21 for the historical NeoForge
1.21.2/Sodium combination. Iris shader interfaces remain deferred, and Voxy/far-LOD rendering
needs its own integration. No Forge or NeoForge 20w14infinite artifact is provided.

Build helpers select the required historical Gradle toolchains and stop completed build daemons.
The source tree includes the expanded NeoForge CI matrix and native regression tools. See
[NEOFORGE_COMPATIBILITY.md](NEOFORGE_COMPATIBILITY.md),
[INFINITE_COMPATIBILITY.md](INFINITE_COMPATIBILITY.md) and
[ROADMAP.md](ROADMAP.md) for implementation and verification details. Release tag: **`1.0.4`**.

## 1.0.3 — 2026-10-31

Stable release for all 35 supported Fabric versions from Minecraft 1.16.5 through 26.3,
plus NeoForge on Minecraft 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2 and 26.3. Each target has a
complete build and a no-render alternative, for 82 exact-version JARs in total.

- Add the NeoForge target for Minecraft 1.21.11, with Java 21 complete/no-render artifacts,
  strict packaged regressions, real save/reopen and graphical-client checks. Adapt its
  recompiled Snow Golem callback name while retaining the shared aiming implementation.
- Draw the dimension settings screen's background explicitly on Minecraft 1.16.5–1.20.1.
  The screen now replaces the previous menu instead of retaining its text and buttons behind
  the settings controls. Later versions retain their native automatic background rendering.
- Show the dimension attributes button when opening More World Options on Minecraft 1.16.5.
  On 1.16.5–1.19.3, place it beside Bonus Chest in the right column, aligned with the native
  150×20 controls and clear of Import Settings. The tabbed layout introduced in 1.19.4 keeps
  its separate row under More.
- Add an optional Fabric 1.16.5 renderer bridge for Sodium 0.2.0+build.4. Looping worlds now
  submit ordinary terrain and periodic copies through Sodium's native buffers and shaders,
  instead of cancelling its terrain pass and leaving every block invisible. Both native
  drawing backends, boundary block/light snapshots and snapshot invalidation are covered.
  Sodium remains optional; no-render builds omit this rendering bridge.
- Extend server-authoritative light updates to Fabric on Minecraft 1.16.5–1.21.11.
  Clients inside the chunk viewing area now receive sky-light changes after enabling looping,
  changing sky modes or restoring normal lighting. Previously, lower sections could retain
  daylight while higher sections were correctly dark; the synchronization fix in 1.0.2 only
  covered Minecraft 26.1–26.3.
- Run the native chunk light-packet regression on every supported Minecraft version, including
  interior/border recipients, mode restoration, new chunk holders and server cleanup.

Existing world data and dimension settings are preserved. Install one variant matching the
Minecraft version and loader on both the server and clients; Fabric builds require Fabric API.
NeoForge 1.21.11 requires Java 21 and is tested with NeoForge 21.11.48. The Sodium integration
is specific to Fabric 1.16.5 with Sodium 0.2.0+build.4; other replacement renderers are outside
the verified scope. See the [verification guide](https://github.com/FrogBishop/Biblioteca/blob/1.0.3/README.md#verification)
for regression coverage and graphical checks. Release tag: **`1.0.3`**.

## 1.0.2 — 2026-10-30

Stable release for all 35 supported Fabric versions from Minecraft 1.16.5 through 26.3,
plus NeoForge on Minecraft 26.1, 26.1.1, 26.1.2, 26.2 and 26.3. Each target has a complete
build and a no-render alternative, for 80 exact-version JARs in total.

### Fixes and loader support

- Add the five NeoForge targets, sharing gameplay, world data, commands and rendering with Fabric.
- Keep dimension settings active until native chunk saving, lighting work and level shutdown
  finish. This addresses the save/quit hang and heap exhaustion reported with looping worlds.
- Reduce redundant light updates during bulk chunk rebuilding in the modern sky-light engine,
  avoiding large memory spikes when previously lit chunks reload together.
- On Minecraft 26.1–26.3, send server-computed sky-light updates to every chunk watcher.
  Digging shafts and replacing roofs now update lighting for clients inside the watched area.

### Installation and distribution

- Multiplayer requires Biblioteca on both sides. Servers may use no-render while clients use
  the complete build; match the base mod release, Minecraft version and loader.
- Fabric builds require Fabric API. NeoForge builds require NeoForge and do not use Fabric API.
- CurseForge provides no-render as an Additional File. Modrinth publishes complete and no-render
  builds in separate projects, with one executable JAR per version.
- Add reproducible release previews, external token configuration, artifact hash checks,
  per-platform upload receipts and project-description synchronization.

The regression suite covers every Fabric version and both variants of each NeoForge target.
Real save/reopen and graphical checks have additional version-specific coverage; see
[verification](https://github.com/FrogBishop/Biblioteca/blob/1.0.2/README.md#verification) and the
[NeoForge guide](https://github.com/FrogBishop/Biblioteca/blob/1.0.2/platforms/neoforge-26.3/README.md#validation-evidence-and-limits)
for the tested scope. Release tag: **`1.0.2`**.

## 1.0.0

Fabric / all 35 formal releases from Minecraft 1.16.5 through 26.3. Synchronized with main commit `603f9a7`. This release includes three sky-light modes, live data-pack dimension
settings, and fixes for movement, navigation, lighting and ranged combat across the boundary.

### Added

- Three sky-light modes: `disabled`, `looping` (the existing default), and `hybrid`. Hybrid uses
  vanilla sky exposure up to the dimension's actual top while propagation, attenuation, occlusion
  and sampling remain periodic. This preserves daylight above an ordinary bedrock floor.
- `/biblioteca sky_light <disabled|looping|hybrid>` selects the current dimension's mode with Tab
  completion; omitting the mode queries it. It replaces `no_sky_light` and requires mode names
  instead of booleans. **Dimension Attributes** has a three-state Sky light button with translated
  labels and mode explanations; the other settings buttons have no tooltips. The footer notes
  that settings can also be changed using `/biblioteca` during play.
- Sky-light modes persist in `sky_light_mode` and synchronize to clients. Old saved disabled
  entries migrate to `disabled`; false/absent retains `looping`. Explicit new settings win over
  legacy entries, and the older pre-0.67 `sky_light` key does not conflict with the new map.
- `/biblioteca looping set` suggests loaded dimension IDs and supports Tab completion, including
  custom dimensions. It uses the vanilla dimension argument so multiplayer clients receive the
  same completion behavior.
- The world-creation **Dimension Attributes** page includes dimensions from the selected world
  preset and enabled data packs. It reads the latest successfully loaded context, updates after
  pack changes, and retains edits by dimension ID when rows are reordered. A scrollable list,
  wrapped column headings and full-ID tooltips support many dimensions and long custom IDs.

### Fixed

- Mobs standing on the top row now aim at the nearby periodic target instead of firing almost
  vertically after their projectile's spawn position wraps to the bottom. Skeleton variants,
  snow golems, drowned, witches, llamas, illusioners and mob crossbows correct the target delta
  before applying vanilla ballistic compensation. Blaze, ghast and wither shots, breeze range
  and aim, and shulker-bullet homing use the same nearby-copy rule.
- Server projectile and multi-hit rays clip the periodic target hitbox. A projectile spawned
  across the coordinate seam retains owner protection until it actually leaves the shooter and
  passengers. Direct look targets and the gaze cones used by endermen/creakings also use nearby
  eye coordinates. Ordinary dimensions, sight-distance limits and real block occlusion remain
  unchanged.
- Sky light now follows the vertical loop. In `looping` mode, only columns transparent through
  the entire period supply direct sky; diffuse light crosses both seam directions with normal
  opacity and shape occlusion. Queries above the top row no longer inject level-15 sky into water or terrain faces.
  Closing a source retracts its light, and seam updates rebuild the opposite row's mesh.
- Saved sky light is rebuilt when chunks load, looping changes or the sky mode changes; empty
  sections retain explicit light data for client synchronization, and attribute changes refresh baked terrain lighting.
  `disabled` suppresses sky light; non-looping worlds keep vanilla behavior.
  **Behavior change:** a complete bedrock floor prevents all direct sky sources in `looping`
  mode. Such worlds can select `hybrid`, open a full-period column, or use block lights.
- Leashes remain attached when either endpoint crosses the boundary. The leash's own
  bounding-box-center distance and attachment-point spring calculation now use the nearest
  periodic copy. Slack-leash following and the rendered endpoints use that same direction;
  a genuinely overlong leash still breaks at its normal distance.
- Players and mobs no longer briefly disappear during repeated or buffered seam crossings.
  Previous camera/body rows are folded independently, including absolute position packets;
  linear interpolation keeps its remaining target nearby after a crossing, and appended
  stepped packets continue in the buffered path's coordinate frame.
- Ground mobs can pathfind down through the world's bottom to its top as well as in the
  opposite direction. The walking evaluator recognizes support below the stored bottom row,
  downward scans cover one periodic copy, and pathfinding collision checks read the matching
  wrapped block. Maximum safe fall distances and non-looping dimensions retain vanilla rules.

### Multiversion adaptation

- Retain all 35 exact Minecraft targets and produce 70 full/no-render artifacts named
  `biblioteca-1.0.0+<minecraft>[-norender].jar`.
- Adapt three-mode sky light to both the pre-1.20 inverse-level graph and the later queued engine.
  Saved-light rebuilds, explicit empty-section packets and periodic light notifications work in both.
- Read live creation settings through each era's world-generation/preset context; older screens
  use native buttons in a scrollable list with wheel and arrow controls.
- Adapt leash forces/rendering, walk-support bounds, projectile constructors/hit tests and
  gaze APIs at their native version boundaries. Features absent from old Minecraft, such as
  breeze mobs, have no corresponding hook there.

### Development

- Updated the base mod version and artifact names to `1.0.0`; the no-render manifest reports
  `1.0.0+<minecraft>-norender`. The GitHub README documents implementation and development; `modrinth.md`
  provides shared user-facing copy for Modrinth and CurseForge, with complete HTTPS links.
- Added native mob target-acquisition, sight, gaze, ranged-attack/spawn and projectile-hit checks
  in 16- and 384-row fixtures. They compare seam shots with ordinary local trajectories, cover
  both crossing directions, native fireball/breeze goals and shulker homing, and ensure ballistic
  lift is preserved even when it exceeds half a short world's height.
- Extended `verify_matrix.py --checks` with native light-engine, command and dimension-model
  checks on every node. The 26.3 node also runs the relocated main 1.0.0 regression suite.
  Reports are written to `build/validation`; no saved world or graphics device is started.
- Added command completion and dimension-configuration regressions, including context changes,
  all four saved attributes and a 67-row list at several GUI sizes.
- Added native sky-light and water-vertex checks covering source/occlusion changes, both seam
  directions, queue convergence, new/saved/reloaded chunks, client light layers, topology toggles,
  three-mode rebuilds, vanilla exposure, custom heights and independent block-light propagation/removal.
- Added enum command completion, three-state GUI cycling, old-save migration, SavedData/packet
  round trips, and client mode/light-packet ordering checks.

## 0.676.7

### Expanded release coverage

- Added every missing formal release back to 1.16.5: 1.16.5, 1.17, 1.17.1, 1.18, 1.18.1,
  1.18.2, 1.19, 1.19.1, 1.19.2, 1.19.3, 1.19.4, 1.20, 1.20.1, 1.20.2 and 1.20.3.
  The complete matrix now has 35 exact-version full artifacts and 35 matching no-render artifacts.
- Added 1.16 fixed-function terrain drawing, older visible-source lists, buffered vertex uploads
  and snapshot sampling. All rendering generations retain shared source VBOs and global alpha order.
- Adapted the old height constants, collision streams, light propagation, entity storage, movement,
  spawning, beacon ticks, sounds, world-creation controls, networking and SavedData lifecycle.
- Fixed old dedicated-server calls to client-only convenience methods: explicit UTF length on
  state decoding and typed field accessors for beacon sections/colours.
- Prepare the full Fabric API bundle and all nested runtime modules through Loom, retaining the
  actual old/new umbrella dependency ID. Development runs and validation use those same modules.
- Added side-specific API linkage checks and native behavior fixtures for old storage/interpolation.
  All 70 client/server validation runs and all 70 release-package audits passed. These are headless
  checks, not in-game visual/audio testing. Old Minecraft artifacts require Java 17 or newer.

### Multiversion adaptation

- Initially ported the fixes in main's 0.67.67 and 0.676.7 to the original 20 releases, 1.20.4 through 26.3.
  Older releases use their native interpolation, explosion, interaction and decoration APIs;
  locator-bar hooks apply from 1.21.6, attack components from 1.21.11, and sapling height
  guards from 26.1. Earlier versions retain the equivalent older behavior.
- Keep previous rows local across repeated unwrapped writes and choose stored linear targets
  again after intermediate crossings. Filter capped entity searches before applying the cap,
  preserve nested queries, and include the newer short-circuit entity-search API.
- Preserve movement and interaction hooks in the no-render variants. Opposite-boundary mesh
  invalidation was already present in this branch and remains in use.
- Add transformed-entity regression checks for 16- and 384-row worlds, alongside strict
  client/server loading and release-artifact audits. See PARITY.md for tested scope.

### Fixed

- Players and mobs crossing the boundary no longer flicker. A stepped movement path can hold rows
  on both sides of the seam; it is unwrapped one step at a time, and a committed row that is a
  whole period away from the row still on screen moves that row with it instead of letting the
  renderer interpolate through the world.
- Mobs walk to a target across the boundary. A path target was folded into the stored period,
  which put it a whole world height away from the mob and outside the search area, so the mob
  only acquired its target and stood still. Targets are now moved to the copy nearest the mob,
  and the ground-surface search in front of a destination walks the ring instead of scanning
  the whole world column below it.
- A spawn egg used on a block one row below the top row no longer places the mob inside that
  block. The surface search reads rows outside the world through the chunk while the entity's
  temporary row has already been folded, so the two frames disagree and the estimate moves the
  mob one row too low. The search now reads through the level and measures the box in the spawn
  position's frame.
- Tall paintings can be placed at the top of the world. The support and collision checks read
  rows outside the world through the chunk and the section-based block scan, which answer air
  there, so a decoration whose rows are the top row and the rows below the world failed its
  placement test. Those checks now read through the level, which folds, and a painting can span
  the seam at any height.

### Changed

- Version is now `0.676.7`.

### Notes

- These are follow-ups to the seam work in `0.67.67`. Each one was a place where vanilla compared
  a folded row with an unfolded one: a stepped movement path, a path target, a decoration's
  support scan, and the surface search under a spawn position.

## 0.67.67

### Fixed

- Entity searches return what is in the box on the ring. A search box within reach of a seam is
  widened by one world height and its results are filtered by the ring position of each entity, so
  AI goals, explosions, effects and command selectors see the entities beside them rather than
  only the ones beside them in absolute space.
- Explosions across the boundary damage and throw entities. The visibility samples and the
  knockback direction use the copy of the entity nearest the blast, instead of a body a whole world
  height away.
- Mobs are no longer despawned when their player crosses the boundary. Distances between entities
  are measured around the ring, which also corrects nearest-player selection, AI reach checks,
  melee range and leashes.
- Another player's name tag stays visible across the boundary. Entity render distance is measured
  around the ring, which also corrects entity shadows at the seam.
- Other players and mobs crossing the boundary move smoothly instead of snapping. Movement and
  teleport packets choose the target copy nearest the entity, the previous position is folded with
  it, and the "too far to interpolate" test uses the ring distance.
- The locator bar draws each waypoint at its ring distance and pitch, so dot size and up/down
  arrows are correct across the boundary.
- Mobs can pathfind across the boundary. The pathfinding snapshot now answers rows outside the
  stored period from the rows the ring puts there instead of air, path nodes and look targets are
  placed on the copy nearest the mob, and ground navigation folds its destination before the
  surface search.
- Mobs can see across the boundary: line of sight measures eye rows around the ring.
- A spawn egg used on the top face of the top row places the mob on the ring row above instead of
  inside the block. Entity spawning now folds the spawn position before the surface search.
- Villagers and other entities can be attacked and interacted with across the boundary. Interaction
  and attack reach, the client's crosshair pick, and the click location sent with an interaction
  are all ring-aware.
- Paintings and item frames can be placed across the boundary, including decorations that span it.
  A hanging entity's position, bounding box and saved attachment are now folded together, and block
  items receive the folded block position rather than an out-of-range copy.
- Saplings on the top row grow. The bone meal build-height check and the tree height check no
  longer treat the ring as having a ceiling; the random-tick light check already reads the open
  sky above the top row and needed no change.
- Faces exposed by breaking a block on either seam row are rebuilt immediately. Changing a block in
  the bottom section also dirties the top section, and the other way round, because each compiles
  against one row of the other.
- A falling block that crosses the boundary is placed as a block instead of being dropped as an
  item. The out-of-world fallback no longer reads the bottom row as "below the world".

### Changed

- Version is now `0.67.67`.
- Documented the ring-aware distance and search rules in the README, the performance notes and the
  player description, and cleaned up the new hooks: sorted imports, removed a search-widening hook
  that `Level.getEntities` now covers, and corrected comments that described the earlier behaviour.

### Notes

- The fixes are additional Mixins beside the existing ones; each hook documents the vanilla
  assumption it removes. `SeamPositions` gained nearest-copy helpers for points, boxes and
  distances, and `Level.getEntities` is now the single place where a search area is widened, so
  new code can keep using ordinary vanilla queries and still see the ring.
- Entity searches are only widened within 16 rows of a seam, and distance queries only fold when
  the two rows are closer around the ring, so code away from the boundary runs unchanged.

## 0.67.0

### Multiversion adaptation

- Adapted the 0.6.7/0.67.0 reference implementation to all 20 declared Minecraft releases,
  from 1.20.4 through 26.3. Each node now has its own full and no-render artifacts.
- Added native terrain submission adapters for classic OpenGL, GPU draw lists, shared Uber
  buffers and RenderPearl. Copies share vertex meshes; non-OIT alpha ordering is global across
  source sections and visible periods. Native pass replay per periodic layer was removed.
- Added weather geometry/impacts, positional audio/subtitles, entity and block-entity visibility,
  bounded beacon beams, boundary snapshot neighbours and the preload option on every node.
- Added 1.20.4's inline block reach checks and version-specific movement validation. Removed
  reflective beacon colour calls and retained each release's native constructor/API.
- Worked around incorrect compressed-centroid Z access in 1.21.9–26.1.2 and invalidated the
  opposite boundary's mesh when an edge block changes.
- Restored strict required injections. Added per-version Fabric loading, codec/network/render
  data regressions and distribution/refmap audits. See PARITY.md for validation scope.

### Fixed

- Rain and snow are visible across the boundary where the world's top and bottom meet. Weather
  columns now repeat by world height within the normal weather radius, using each source layer's
  biome and lighting and stopping at its terrain surface instead of extending into the ground.
- Rain impacts can be heard across the boundary, including the sheltered rain sound. Splash
  particles and smoke where rain hits lava, magma or lit campfires use the same nearby surface.
- Local and entity-bound sounds use periodic distance and direction, including thunder, ambient
  block sounds, distance-delayed playback and sounds already playing when the listener crosses
  the boundary. Sound subtitles use the matching audible range and direction arrows.
- Entity-bound sound broadcasts, global event directions and particle effects sent to an individual
  player now account for the boundary on the server too.

### Changed

- Version is now `0.67.0`.
- Removed the forced OIT override in looping dimensions. The vanilla **Improved Transparency**
  setting now selects the render path, including on GPUs where OIT is available.
- Added conventional translucent terrain rendering when OIT is off: each visible periodic copy
  has its own sorted indices, and quad orders are merged across sections and copies from far to
  near. Vertex meshes stay shared; both direct and indirect draws are supported. Turn Improved
  Transparency off to test this path on an OIT-capable GPU.
- Renamed the lighting attributes, commands and saved-data keys to `no_void_fog` and
  `no_sky_light`, and inverted their meaning. Both default to `false`, keeping vanilla void
  fog and sky light in looping dimensions; `true` disables the corresponding effect.
- Updated the create-world labels and buttons: **No void fog** switches between **Keep fog**
  and **Disable fog**, and **No sky light** between **Keep skylight** and **Disable skylight**.
  Chinese labels and the player guide follow the same meaning.
- Recommend enabling OIT on newer supported GPUs for better performance. The Modrinth
  description now focuses on player setup and settings; the GitHub README documents the
  toolchain, architecture, rendering contracts and development checks.
- Removed redundant draw-group accessors, unused helpers and raw collection casts. Corrected
  outdated comments about coordinate folding, frustum results, beacon copies and render data.
- Track the version and removed-Mixin list as inputs when generating the no-render manifest,
  so incremental builds refresh the variant metadata when either changes.

### Manual migration

Old `void_fog` / `sky_light` saved settings are not converted automatically. The new attributes
start at `false` when their keys are absent. To preserve an existing world's appearance, stand
in each affected looping dimension and run the new command with the **opposite** boolean:

| Previous setting | New command for the same effect |
|---|---|
| `/biblioteca voidfog false` (old default: fog hidden) | `/biblioteca no_void_fog true` |
| `/biblioteca voidfog true` (fog shown) | `/biblioteca no_void_fog false` |
| `/biblioteca skylight false` (old default: sky light removed) | `/biblioteca no_sky_light true` |
| `/biblioteca skylight true` (sky light kept) | `/biblioteca no_sky_light false` |

The commands save the new settings with the world. To keep the old defaults, set both new
attributes to `true` in every looping dimension. Simply renaming the old saved-data keys would
reverse the effects, because the stored dimension lists now identify where effects are disabled.

## 0.6.7

### Fixed

- Guests can cross the Y seam. The server now folds the requested Y of a movement or vehicle
  packet onto the ring copy nearest the player before running the "moved too quickly" check.
- Other players' particles are visible across the seam. Client-side particle spawns are moved
  to the ring layer nearest the camera, and server-side effect broadcasts are rebuilt per
  listener at the copy each listener can see.
- `Seam crossings` now increments. The previous fast path skipped the fold whenever both the
  current and the requested row were inside the world, which is exactly how a client-folded
  crossing arrives.

### Added

- **Void fog** and **Sky light** as per-dimension attributes, with create-world columns,
  `/biblioteca voidfog` and `/biblioteca skylight` commands, saved data and client sync.
- **Seam crossings** statistic, counted from the movement packet that actually changes the ring
  copy (walking, flying or riding), not from a tick loop.

### Changed

- Version numbering is now `0.6.7`.
- Y-coordinate folding lives in one helper (`SeamPositions`) instead of being repeated in every
  mixin.
- Removed the per-tick wrapping mixins for minecarts, falling blocks and primed TNT: all
  position writes go through `Entity.setPosRaw`, which the entity mixin already folds.
- Replaced the remaining `@Overwrite` handlers with cancellable injections.
- Updated README, player guide and performance notes; removed unused API.

## Before 0.6.7

Development builds were numbered `0.0.x` and were not formally released. They established the
ring, the mirrored renderer, block and entity folding, the beacon and lighting behaviour, the
`-norender` server jar, and the create-world configuration screen.
