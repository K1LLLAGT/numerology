# Decisions

| # | Decision | Reason |
|---|----------|--------|
| 1 | App name: **Numeris** | Confirmed by user |
| 2 | applicationId: **net.k1lllagt.numerology** | Confirmed by user; permanent once published |
| 3 | Java toolchain: **17** (JDK 21 installed, 17 used for compile targets) | AGP 8.7.3 requires ≥17; 17 matches CI default |
| 4 | Gradle wrapper: **8.11.1** | Reused from UltimateAndroidFileManager; known-good on this device |
| 5 | AGP / Kotlin: **8.7.3 / 2.0.21** | Same set as UltimateAndroidFileManager; avoids re-resolving compatibility |
| 6 | DI: **Koin 4.0** (not Hilt) | Specified in constraints; avoids heavy KSP annotation processing on-device |
| 7 | compileSdk / targetSdk: **35** | Highest platform installed; meets current Play Console requirement |
| 8 | Local build mode: **debug APK locally, release AAB via CI** | Signing on Termux adds complexity; CI handles signing cleanly with secrets |
| 9 | Reused from UltimateAndroidFileManager: Gradle wrapper, CI/CD workflow structure, version set | Avoids duplicating known-working configuration |
| 10 | `NumerologyCalculator` is a Kotlin `object` — not bound in Koin | Stateless singleton; direct call avoids unnecessary DI indirection |
| 11 | `kotlinOptions.jvmTarget = "17"` (not `jvmToolchain(17)`) | `jvmToolchain` triggers a JVM service lookup that fails in Termux |
| 12 | `FontVariation.weight(Int)` — not Float | Compose BOM 2024.12.01 changed the overload; `@OptIn(ExperimentalTextApi::class)` required |
| 13 | CI `versionCode` = `github.run_number`, `versionName` = tag minus leading `v` | Monotonically increasing code with no manual bookkeeping; name matches semver |
| 14 | Signing env vars (`NUMERIS_KEYSTORE_PATH` etc.) checked at config time | Allows unsigned debug builds locally; CI injects env vars for release only |
| 15 | `WindowSizeClass >= Medium` → 2-column grid in ProfilesScreen | Tablets/foldables get a denser layout; all other screens remain single-column |
