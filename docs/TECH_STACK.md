# Technology Stack — Macha

## Platform decision
**Android-native (Kotlin + Jetpack Compose)** is the primary direction. All three references are
Android apps and the richest, most reliable music experiences here are Android-specific (Media3
session, notification/lock-screen, Android Auto, scoped storage). Research confirmed no compelling
technical reason to diverge.

## Language & build

| Concern | Choice | Version (pinned in `gradle/libs.versions.toml`) | Why |
|---------|--------|-----------------------------------------------|-----|
| Language | Kotlin | 2.0.x (stable; not 2.3 alpha) | Stability for a shippable build |
| Build | Android Gradle Plugin | 8.7.x | Stable with Kotlin 2.0 + Compose compiler |
| UI | Jetpack Compose + Material 3 | Compose BOM 2024.x / M3 1.2.x | Declarative, reactive, accessible |
| Compiler | Compose Compiler plugin | matches Kotlin | Avoids manual version skew |
| DI | Hilt (Dagger) | 2.51.x | Android-standard, compile-time graph |
| Async | Kotlin Coroutines + Flow | 1.8.x | Reactive UI + structured concurrency |

## Media & audio
| Concern | Choice | Why |
|---------|--------|-----|
| Player | AndroidX Media3 ExoPlayer (`media3-exoplayer`) | Reference-standard, extensible |
| Session/Notification | `media3-session` | `MediaLibraryService`, lock-screen, MediaButtons |
| Network source | `media3-datasource-okhttp` + `ResolvingDataSource` | Resolve item id → URL; offline cache |
| Offline cache | `media3-datasource` `SimpleCache` + `CacheDataSource` | Disk cache with ignore-on-error |
| Audio FX | Custom Media3 `AudioProcessor`s (Kotlin) | No native dependency in v1 (see Compliance) |
| Loudness | `LoudnessEnhancer` (framework) | Bass/volume boost where supported |

## Data & storage
| Concern | Choice | Why |
|---------|--------|-----|
| Local DB | Room 2.6.x (+ KSP) | Type-safe, migrations, testable |
| Preferences | DataStore Preferences 1.1.x | Coroutine-first settings |
| Local scan | MediaStore (scoped) | Privacy-respecting local library |
| Images | Coil 2.x (`coil-compose`, `coil-network-okhttp`) | Async, memory-efficient artwork |
| Palette | AndroidX Palette | Artwork → dynamic theme seed |

## UI / design
| Concern | Choice | Why |
|---------|--------|-----|
| Dynamic color | `materialKolor` 4.x | Material-You palette from arbitrary seed (pre-Android 12) |
| Charts (stats) | `vico` 1.7.x | On-device listening stats |
| Reorder | `reorderable` (Calvin) | Drag-to-reorder playlists/queue |
| Shimmer | `compose-shimmer` | Loading states |
| Blur/glass | `haze` 1.x (Compose `RenderEffect` wrapper) | Translucent surfaces, device-safe |
| Adaptive nav | M3 `NavigationSuiteScaffold` | Phone/tablet/foldable |

## Optional / deferred
| Concern | Choice | Status |
|---------|--------|--------|
| Streaming extraction | `innertube`-style client (optional module) | **DEFER** to a clearly-flagged optional module; no bundled creds |
| Lyrics translation | Ktor + user API key | **OPTIONAL**, config-gated |
| Networking (if needed) | Ktor 2.x client | Used only by optional sources/translation |
| Background work | WorkManager 2.9.x | Download manager (phase 8) |

## Dependency policy
- **No analytics, no crash-reporting SDKs, no ad SDKs.** Privacy is a product requirement.
- **No native (C/C++) dependencies in v1.** Everything is Kotlin/Compose/Media3.
- Pin every dependency in a single version catalog; enable Dependabot/Renovate.
- Prefer AndroidX + first-party libraries; minimize third-party surface for auditability.

## Minimum / target
- `minSdk = 24` (Android 7.0) for broad reach; `targetSdk`/`compileSdk = 34+`.
- `vectorDrawables.useSupportLibrary = true`; baseline profiles via `profileinstaller` (phase 10).
