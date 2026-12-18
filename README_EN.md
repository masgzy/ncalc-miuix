![Wallpaper](art/wallpaper.png)

# NCalc++ Calculator (ncalc-miuix)

[![CI](https://github.com/masgzy/ncalc-miuix/actions/workflows/ci.yml/badge.svg)](https://github.com/masgzy/ncalc-miuix/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/masgzy/ncalc-miuix?include_prereleases)](https://github.com/masgzy/ncalc-miuix/releases)
[![Kotlin](https://img.shields.io/badge/kotlin-2.4.21-7F52FF)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/jetpack%20compose-1.12-4285F4)](https://developer.android.com/compose)
[![miuix](https://img.shields.io/badge/UI-miuix%200.9.4-FF6900)](https://github.com/compose-miuix-ui/miuix)
[![API](https://img.shields.io/badge/API-27%20to%2036-3DDC84)](https://developer.android.com/about/versions)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

English | [简体中文](README.md)

> [!CAUTION]
> **Signing key change (alpha.4+sig):** Earlier CI artifacts used a shared signing key that carries a risk of exposure; there is currently no known evidence of an actual leak. Android does not allow an APK signed with a different certificate to update an installed copy. Back up any data you need, uninstall the old app, then install the new APK. If you do not want to uninstall, you may try the signature-verification patch in [LSPosed CorePatch N](https://github.com/LSPosed/CorePatch/releases) on a compatible device. Compatibility is not guaranteed. CI test builds use a separate `.ci` application ID and CI signing key.

## Overview

**NCalc++** is a modern rewrite of the classic open-source calculator [ncalc / Calculator N+](https://github.com/tranleduy2000/ncalc) by TranLeDuy:

- **Fully rewritten UI**: Kotlin + Jetpack Compose + [miuix](https://github.com/compose-miuix-ui/miuix) (a Compose Multiplatform component library in Xiaomi HyperOS design style), replacing the 2017-era Java + support-library UI
- **Reused math kernel**: the prebuilt Symja CAS engine AAR from the original project (`symja/` module) — exact integer arithmetic, fractions and function evaluation behave exactly like the original
- **Built for small screens**: designed around an Android 8.1 (API 27) watch-class device with a 385×320, 88ppi, ~5.71in display; all layouts are weight-based with auto-sizing text, so it works on near-square viewports from 320 to 560dp wide

The original Java project is kept untouched in [`legacy/`](legacy/) for reference (no longer buildable since the jcenter shutdown) and is excluded from the build.

## Features

| Module | Description |
| --- | --- |
| Calculator | Live result preview; exact integers (9^999 keeps full precision); automatic decimal/scientific notation; `sin cos tan ln log √ π ^`; one-tap RAD/DEG angle mode switch; balanced parentheses |
| Plotting | y = f(x) curve on a Canvas, adaptive y-scaling (percentile-clamped so spikes don't flatten the view), gaps at discontinuities; horizontal pan, pinch zoom (anchored at the pinch point), double-tap to reset |
| Equation solver | Single equations and systems (`;` separated, e.g. `x+y=5;x-y=1`), variables auto-detected, exact Symja solutions; one-tap exact/decimal switch (numericizes root by root) |
| Matrix ops | Determinant, inverse, transpose, reduced row echelon form (RREF); cells accept expressions like `1/2`, `sqrt(2)`, `2^10` |
| History | Persists the last 100 calculations; tap any entry to load it back into the calculator |
| Unit converter | 8 categories, 50+ units: length, mass, temperature, area, volume, speed, time, data (both KB and KiB systems); lives inside the Tools tab |
| Settings | Theme (system / light / dark), key-press vibration, clear history |
| Localization | 简体中文, English, Deutsch, Español, Français, Polski, Русский, Tiếng Việt |

## Tech stack

| Component | Version |
| --- | --- |
| Kotlin | 2.4.21 (with the Compose compiler plugin) |
| Android Gradle Plugin | 9.5.2 |
| Gradle | 9.9.2 |
| miuix | 0.9.4 (`miuix-ui` / `miuix-preference`) |
| androidx.compose | 1.12 (aligned transitively via miuix, no BOM needed) |
| minSdk / targetSdk / compileSdk | 27 / 36 / 37.2 |

## Building

Requirements: JDK 17+ and the Android SDK (platform 37).

```bash
# Debug APK
./gradlew assembleDebug

# Signed release APK (reads env vars; configured automatically in CI)
KEYSTORE_FILE=/path/to/keystore.jks \
KEYSTORE_PASSWORD=... \
KEY_ALIAS=... \
KEY_PASSWORD=... \
./gradlew assembleRelease
```

Output goes to `app/build/outputs/apk/`.

## CI / signing

[`.github/workflows/ci.yml`](.github/workflows/ci.yml) provides a Tests & Build pipeline:

- Unit tests → `assembleDebug` + `assembleRelease` → Lint (non-blocking) → APK artifacts (kept 30 days)
- Every action runs on the node24 runtime (checkout v7 / setup-java v6 / setup-gradle v6 / upload-artifact v7) — no Node.js 20 deprecation warnings
- **Automatic signing**: configure the repo secrets `KEYSTORE_BASE64` (Base64 of the `.jks` file), `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`; release APKs are signed automatically and fall back to unsigned when secrets are unavailable (e.g. fork PRs)
- The keystore only lives in `$RUNNER_TEMP` and is wiped after the job — never in logs or artifacts
- The pipeline includes a `hashFiles` guard and concurrency cancellation

## Project layout

```
├── app/                    # the new app (Kotlin + Compose + miuix)
│   └── src/main/
│       ├── java/io/github/masgzy/ncalcplus/
│       │   ├── calc/       # calculator screen + Symja evaluator wrapper
│       │   ├── graph/      # function plotting (Canvas sampling)
│       │   ├── tools/      # tools tab: equation solver / matrix ops
│       │   ├── convert/    # unit converter (8 categories)
│       │   ├── history/    # calculation history
│       │   ├── settings/   # settings
│       │   ├── data/       # SharedPreferences persistence
│       │   └── ui/         # theme, nav icons, shared components
│       └── res/            # strings in 8 languages + icons
├── symja/                  # Symja CAS engine AAR wrapper module
├── legacy/                 # original Java project (not built, reference only)
└── .github/workflows/      # CI (Tests & Build)
```

## Acknowledgements

- [TranLeDuy/ncalc](https://github.com/tranleduy2000/ncalc) — the original project and the Symja artifacts
- [compose-miuix-ui/miuix](https://github.com/compose-miuix-ui/miuix) — HyperOS-style Compose components
- [axkr/symja_android_library](https://github.com/axkr/symja_android_library) — the computer algebra engine
- [SukiSU-Ultra](https://github.com/SukiSU-Ultra/SukiSU-Ultra) — reference for shipping miuix in a real Android app

## License

[GNU GPL v3](LICENSE). The original `Calculator N+` is GPL-3.0 licensed; this project and the `legacy/` directory inherit the same license.

		Copyright 2017 Tran Le Duy
		Copyright 2026 Masgzy

	This program is free software: you can redistribute it and/or modify
	it under the terms of the GNU General Public License as published by
	the Free Software Foundation, either version 3 of the License, or
	(at your option) any later version.
