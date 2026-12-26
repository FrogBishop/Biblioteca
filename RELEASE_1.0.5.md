# Biblioteca 1.0.5

Released December 26, 2026, for 38 Fabric and 25 NeoForge targets. Each Minecraft and loader
combination has a complete and a no-render JAR. The GitHub release includes all 126 JARs and
their SHA-256 checksums. The [changelog](CHANGELOG.md) describes the player-facing changes.

## NeoForge updates

| Minecraft | Previous supported minimum | 1.0.5 build and test version |
|---|---|---|
| 1.21.1 | 21.1.266 | 21.1.268 |
| 26.1.2 | 26.1.2.122 | 26.1.2.130 |
| 26.2 | 26.2.0.93 | 26.2.0.95 |
| 26.3 | 26.3.0.98 | 26.3.0.119 |

For each row, the same two release JARs loaded on both the new and the previous NeoForge
version. The Minecraft 26.3 client adapts to the initial positional sound read moving from
`SoundEngine.play` into `playWithoutEvent`. The injector must find exactly one read.
The [full version table](README.md#neoforge-versions) lists the other 21 targets, including
the separate 26.4.0.34-beta and 26.4.1.5-beta builds.

NeoForge 1.20.2 and 1.20.3 inherit their collision, neighbor update, reach and crossbow
adapters from the 1.20.1 port. This keeps their older Mixin implementation from silently
skipping interface handlers. The loader check now treats that diagnostic as a failure.

## Release verification

| Check | Coverage |
|---|---|
| Fabric native Mixin and gameplay checks | 38 game targets on client and dedicated-server classpaths, 76 runs |
| Fabric package audit | All 76 release JARs, including the snapshot's bundled API modules and legacy refmaps |
| NeoForge native FML checks | Both packaged variants on client and dedicated-server classpaths for all 25 targets, 100 runs |
| Earlier NeoForge minimums | The four rows above, two variants and two sides, 16 additional runs with the same release hashes |
| Sodium | 26 packaged client checks, including 1.16.5 Fabric, both new game versions, and the four updated NeoForge targets |
| Publisher | 36 automated tests and a dry run using the release artifacts |

Two graphical runs used the final release files. Fabric 26.4.1 exercised campfire and portal
particles, sculk sensors on both sides of the seam and the wool-occlusion control. NeoForge
26.3.0.119 with Sodium 0.9.4 exercised entity copies, clouds and terrain in a 16-block-high
world. A dedicated server on 26.3.0.119 also created a new world, exercised excavation and
re-roofing, saved, stopped and reopened it.

The earlier 26.4/26.4.1 port tests included four server save/reopen runs and five graphical
client runs. For all eight packages on those game versions, comparison with the release
found changes only to the version metadata and source line numbers in the sound Mixin.
The class instructions, signatures and Mixin annotations match.

## Downloads

The [GitHub release](https://github.com/FrogBishop/Biblioteca/releases/tag/1.0.5) includes both
editions for every target. Modrinth distributes the editions on two projects, with 63 versions
on each. [Complete edition](https://modrinth.com/mod/biblioteca) ·
[No-render edition](https://modrinth.com/mod/biblioteca-norender)

CurseForge distributes the complete JAR as the primary file and no-render as its additional
file for 62 Minecraft and loader combinations. The Fabric snapshot `20w14infinite` is available
on GitHub and Modrinth because CurseForge's game-version catalog has no exact tag for it.
[CurseForge files](https://www.curseforge.com/minecraft/mc-mods/biblioteca/files)
