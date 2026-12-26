# NeoForge for Minecraft 26.4.1

This target builds the complete and no-render editions for Minecraft **26.4.1** using
**NeoForge 26.4.1.5-beta**, Java 25 and ModDevGradle 2.0.151.

Run `python tools/build_neoforge_matrix.py --versions 26.4.1` from the repository root.
The build loads both packaged JARs on the client and dedicated server before copying
them to `build/distributions`. The per-side results are in `build/neoforge-26.4.1/validation/`.
See the [loader matrix](../../NEOFORGE_COMPATIBILITY.md) for the other targets.
