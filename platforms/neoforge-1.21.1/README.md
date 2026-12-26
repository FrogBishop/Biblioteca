# NeoForge 1.21.1

This exact-version target builds complete and no-render artifacts with NeoForge **21.1.268** and Java **21**.
Its declared minimum is **21.1.266**. See the [shared guide](../../NEOFORGE_COMPATIBILITY.md) for installation,
API adaptations, build toolchains and validation scope.

From the repository root:

```text
python tools/build_neoforge_matrix.py --versions 1.21.1
```

Both variants are checked on client and server before collection into `build/distributions`.
Per-target evidence is under `build/neoforge-1.21.1/validation`; the 1.0.5 release checks are
summarized in the [release record](../../RELEASE_1.0.5.md).
