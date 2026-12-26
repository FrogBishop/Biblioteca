# Biblioteca

**Turn a dimension's vertical space into a loop.**

**Version 1.0.5 · Fabric: 20w14infinite and 1.16.5–26.4.1 · NeoForge: 1.20.1–26.4.1**

> *"La biblioteca es ilimitada y periódica."* — Jorge Luis Borges, *Ficciones* (1944)

Travel past the top of the world and continue from the bottom, or fall through the bottom and
arrive at the top. Biblioteca makes the two sides neighbours, with continuous movement and a
repeating view of the world above and below you.

The place where the top and bottom meet is the **boundary**. In a normal Overworld, it joins
`y = 320` to `y = -64` from 1.18 onward; in the vanilla 1.16.5/1.17 Overworld it joins `y = 256` to `y = 0`.

Looping is optional for each dimension and works with existing worlds. The mod keeps normal
world generation and adds no blocks, items or world types. Existing terrain, including bedrock,
stays in place, so solid blocks can still obstruct a passage through the boundary.

## What you can do

- Enable looping independently for the Overworld, Nether, End or a modded dimension.
- Build and interact across the boundary, with block and entity collisions in the right places.
- Use fluids, redstone, pistons and supported plant growth across the top and bottom.
- Decorate and spawn across the boundary: paintings and item frames hang across the seam at any
  height, and a spawn egg puts the mob on the block you clicked instead of inside it.
- See repeated terrain, entity and block-entity copies, periodic beacon beams and multiple cloud layers.
- Fight mobs and trade with villagers on the other side: they see you, path to you, hit you and
  cross the boundary without a visible jump.
- Lead leashed mobs across the boundary and fight with arrows, snowballs, potions and other
  projectiles. Ranged mobs aim and projectiles hit across the top/bottom seam.
- Choose how sky light behaves: disable it, make it fully periodic, or keep vanilla sky exposure
  while light still travels across the boundary.
- See rain and snow across the boundary, with rain splashes, hot-surface smoke and impact sounds.
- Hear positional sounds and see effects from the other side, with matching sound subtitles.
- Keep existing campfire smoke, portal particles and other effects continuous when crossing the boundary.
- Trigger sculk sensors and other game-event listeners across the boundary, with vibration travel
  time and wool occlusion measured along the short route.
- Track your crossings with **Seam crossings** in the vanilla statistics screen.

## Requirements and installation

**Fabric and NeoForge are the supported loaders.** The planned Forge port has been cancelled.
NeoForge support will continue to be maintained and expanded to additional Minecraft versions.

- **Fabric:** Install Fabric API for your game version. On 26.4 and 26.4.1 use Fabric Loader
  **0.20.1** or newer and Fabric API **0.170.1+26.4.1**. Earlier targets require Loader **0.19.5** or newer.
  Supported releases: **1.16.5**, **1.17–1.17.1**, **1.18–1.18.2**, **1.19–1.19.4**, **1.20–1.20.6**, **1.21–1.21.11**, **26.1–26.1.2**, **26.2**, **26.3**, **26.4–26.4.1**.
- **Fabric snapshot:** **20w14infinite (20w14∞)** is also supported. Its required API modules are
  already bundled: **do not install the obsolete Fabric API umbrella for this snapshot**.
- **NeoForge:** separate builds for **1.20.1–1.20.6**, **1.21–1.21.11**, **26.1–26.1.2**, **26.2**, **26.3** and **26.4–26.4.1**.
  These builds require NeoForge for that exact Minecraft version and do not use Fabric API.
- Java **17 or newer** for 20w14infinite and 1.16.5–1.20.4, **21 or newer** for 1.20.5–1.21.11,
  or **25 or newer** for 26.1 and later. Use Java **21** for NeoForge 1.21.2 with Sodium.

The [NeoForge compatibility guide](https://github.com/FrogBishop/Biblioteca/blob/1.0.5/NEOFORGE_COMPATIBILITY.md)
lists the tested loader versions. Some short-lived Minecraft releases use a beta NeoForge build.
20w14infinite is Fabric-only.

Choose the file matching both your Minecraft version and mod loader, and place it in the
instance's `mods` folder. Every supported target has its own full and no-render build:

| File pattern | Use it for |
|---|---|
| `biblioteca-<version>+<minecraft>.jar` | Fabric clients and servers; includes the looping world view. |
| `biblioteca-<version>+<minecraft>-neoforge.jar` | NeoForge clients and servers; includes the looping world view. |
| Either filename with `-norender` before `.jar` | Optional alternative without periodic visuals; useful for dedicated servers. |

For example, the 1.0.5 builds for Minecraft 26.4.1 are `biblioteca-1.0.5+26.4.1.jar` for Fabric
and `biblioteca-1.0.5+26.4.1-neoforge.jar` for NeoForge. The complete JAR is the primary download.
On CurseForge, the no-render alternative is an Additional File. Modrinth versions in the main
project contain the complete build; the no-render edition has its own
[Modrinth project](https://modrinth.com/mod/biblioteca-norender).
Install one Biblioteca variant per instance. **Multiplayer requires Biblioteca on both the
server and clients.** The server may use no-render while clients use the complete build.
Match the base Biblioteca release, Minecraft version and loader on both sides; Fabric
release builds also need Fabric API; the snapshot bundles its required modules.
In singleplayer, one installation also covers the integrated server.

## Enable looping

For a new singleplayer world, open **Create New World → More → Dimension Attributes**. Older
Minecraft versions put the button in **More World Options**. Choose
the settings for each dimension, press **Done**, and create the world. The list includes custom
dimensions from your selected world preset and enabled data packs. After changing data packs,
wait for validation to finish; the page uses the updated dimension list. Scroll to see more
dimensions; older layouts also provide up/down buttons. The sky-setting tooltip includes the dimension ID.

On **20w14infinite**, the list also contains all **43 Easter egg dimensions**, using their original
book strings in every language. You can save their settings before visiting them. Long names have
tooltips, and the list provides paging. This does not change the snapshot's portal passphrases.

For an existing world or a server, use commands. Cheats or operator
permission level 2 are required:

```text
/biblioteca looping set minecraft:overworld true
```

Replace `minecraft:overworld` with the dimension ID you want, such as `minecraft:the_nether`,
`minecraft:the_end` or an ID added by a data pack or another mod. Press **Tab** after
`/biblioteca looping set `, or after part of an ID, to choose from the loaded dimensions.
To turn looping off again:

```text
/biblioteca looping set minecraft:overworld false
```

## Dimension settings

**Y-axis loops**, **Beacon ignores sky** and **No void fog** start off; **Sky light** defaults to
**Periodic**. The beacon, fog and sky-light settings take effect when looping is enabled for that
dimension.

| Setting | Behavior |
|---|---|
| **Y-axis loops** | Connect the world's top and bottom. |
| **Beacon ignores sky** | Allow beacons to use beams that scan around the loop. Enable this to use beacons in a looping dimension. |
| **No void fog** | Hide the vanilla darkening near the bottom of the world. |
| **Sky light** | Choose **Disabled**, **Periodic**, or **Vanilla sky**. Click to cycle modes; hover for details. |

For **No void fog**, `false` keeps fog and `true` disables it. Sky light has three modes:

| Mode | Effect |
|---|---|
| `disabled` — Disabled | Remove sky light; block light sources still work. |
| `looping` — Periodic | Direct sky requires a column transparent through the whole vertical loop. |
| `hybrid` — Vanilla sky | Direct sky uses vanilla exposure, checking from the cell up to the world's top (using that dimension's actual height). |

Both lit modes spread light across the top/bottom boundary with normal attenuation and occlusion.
Water and terrain samples outside the stored height read the corresponding row across the seam.
A complete bedrock floor blocks all direct sky in `looping` mode; choose `hybrid` to keep normal
daylight above the floor while retaining periodic propagation. Existing chunks rebuild their sky
light when modes change. Dimensions without native sky light do not gain it, and non-looping
dimensions retain vanilla lighting.

| Command | Action |
|---|---|
| `/biblioteca looping list` | List the dimensions with looping enabled. |
| `/biblioteca looping set <dimension> <bool>` | Enable or disable looping for that dimension. |
| `/biblioteca beacon <bool>` | Change Beacon ignores sky in the current dimension. |
| `/biblioteca no_void_fog <bool>` | Change No void fog in the current dimension. |
| `/biblioteca sky_light <disabled\|looping\|hybrid>` | Select the sky-light mode in the current dimension; Tab completes all three choices. |
| `/biblioteca diagnostics` | Show the current dimension's bounds, loop and sky settings, and local light values. |

Use `true` or `false` for `<bool>`. Run `beacon`, `no_void_fog` or `sky_light` without a value
to see its current setting. These three commands act on the dimension you are standing in.
`sky_light` replaces the old `no_sky_light` command and takes mode names instead of boolean arguments.

For example, to use beacons and hide void fog with vanilla sky exposure and periodic light:

```text
/biblioteca beacon true
/biblioteca no_void_fog true
/biblioteca sky_light hybrid
```

Settings are saved with the world and synchronized to connected players.

## Transparency and performance

Biblioteca supports water, stained glass and other translucent terrain on every supported
version. **Minecraft 26.3 through 26.4.1** can use the **Improved Transparency** (OIT) option; Biblioteca does
not force it on. Earlier versions use sorted transparency automatically.

**On newer GPUs that support OIT, we recommend enabling Improved Transparency for better
performance.** Find it under **Options → Video Settings**.

On earlier versions, if OIT is unavailable, or if you turn the option off, Biblioteca uses sorted transparency for the
repeated terrain. You can switch it off on an OIT-capable GPU to compare the two paths. Sorting
can cost more CPU time, and intersecting translucent faces can still show artifacts that OIT
handles more accurately.

A high render distance shows more repeated terrain and increases rendering work. Very short
dimensions can be more demanding because many copies fit in view. Reduce render distance if
needed.

**Seam preload (sections)**, also in Video Settings, ranges from **0 to 8**. Higher values prepare
more terrain across the boundary ahead of time and can reduce loading hitches, at the cost of
extra work. The default is `0`; each step adds 16 blocks of preload slack.

**Periodic entity copies** enables additional visible images of entities and block entities,
including distant copies of your first-person player. **Multiple cloud layers** repeats clouds
above and below. Turn either off to reduce drawing work. These are visual copies of the same
world objects. The three rendering controls appear only in the complete build.

## Existing worlds and upgrading

You can enable or disable looping in an existing world. It uses the dimension's existing height;
it does not generate extra vertical terrain or create duplicate blocks, mobs or drops. With
**Periodic entity copies** enabled, the same entity may be visible in several vertical layers;
with it disabled, only its nearest image is drawn.

Version **1.0.5** adds Fabric and NeoForge builds for Minecraft **26.4** and **26.4.1**, including
support for Sodium **0.9.4** on both loaders. It also updates the NeoForge builds used for
Minecraft 1.21.1, 26.1.2, 26.2 and 26.3. Existing worlds keep their saved dimension settings.

When upgrading from versions before **1.0.0**, dimensions that had sky light disabled keep **Disabled**. Other
dimensions use **Periodic**; select **Vanilla sky** (`hybrid`) if you want ordinary daylight above
a bedrock floor. These choices save automatically for each dimension, including custom dimensions
from data packs. The sky-light command is now `/biblioteca sky_light`, using the three mode names
instead of the old boolean command.

In **0.67.0**, the earlier `void_fog` and `sky_light` settings were renamed and inverted. For worlds
from before that change, the old defaults correspond to `/biblioteca no_void_fog true` and
`/biblioteca sky_light disabled` today. See the historical
[manual migration instructions](https://github.com/FrogBishop/Biblioteca/blob/multiversion/CHANGELOG.md#manual-migration)
for the older boolean command table.

## Compatibility and feedback

**Sodium is optional.** Integration covers selected releases across supported Fabric and NeoForge
targets, including the Fabric 1.16.5 startup fix. See the
[exact compatibility matrix](https://github.com/FrogBishop/Biblioteca/blob/1.0.5/SODIUM_COMPATIBILITY.md)
for tested versions and the scope of graphical checks. On **NeoForge 26.3**, install
**Sodium 0.9.3-beta.1 or newer** if you use Sodium. No Sodium build is selected for 20w14infinite.

Biblioteca changes Minecraft's world and renderer internals. Mods that replace the same systems
may need compatibility work. Voxy and other far-LOD terrain are not repeated by this vanilla-renderer integration. Shader packs have not been comprehensively tested. The no-render
variant is intended for servers and does not provide the visual loop on a client.

For a bug report, include your Minecraft/mod versions, other installed mods, the log and steps
to reproduce it. For a rendering problem, also include your GPU, render distance, dimension
height and whether Improved Transparency is enabled.

[Source and developer documentation](https://github.com/FrogBishop/Biblioteca/tree/multiversion) ·
[Report an issue](https://github.com/FrogBishop/Biblioteca/issues) ·
[Release history](https://github.com/FrogBishop/Biblioteca/blob/multiversion/CHANGELOG.md)

Author: **FrogBishop**. Inspired by Jorge Luis Borges' *The Library of Babel*.
All project code was generated by generative AI, including DeepSeek v4.1 Flash and GPT 6.3 Astra. Licensed under
[GPLv3](https://github.com/FrogBishop/Biblioteca/blob/multiversion/LICENSE).
