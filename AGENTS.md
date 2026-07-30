# Origin Web — Agent Guide

## Build

- **Single module**, AGP 8.8.2, Gradle 9.4.1, Kotlin 2.1.0, Compose BOM 2025.02.00
- Version catalog: `gradle/libs.versions.toml`
- Room KSP codegen: run `./gradlew :app:kspDebugKotlin` explicitly if Room symbols aren't resolving
- Release builds have `isMinifyEnabled = false`; keep rules in `app/src/main/keepRules/` are all commented out
- Gradle configuration cache is **disabled** in `gradle.properties`

## Commands

| Action | Command |
|--------|---------|
| Build debug | `./gradlew assembleDebug` |
| Unit tests | `./gradlew test` |
| Instrumented tests | `./gradlew connectedAndroidTest` |
| Lint | `./gradlew lint` |

No Makefile or task runner — Gradle only.

## Architecture

- `com.origin.browser` — single package, no Hilt/Dagger (manual DI via `remember` composables)
- State lives in `OriginBrowserApp.kt` (no ViewModel), passed as lambdas down to screen composables
- Navigation is purely boolean-flag-driven in `OriginBrowserApp` (no Jetpack Navigation); overlay screens are dismissed via `BackHandler`
- Settings and tab persistence use `SharedPreferences` ("origin_prefs"); history & bookmarks use Room
- Tab state is serialized to SharedPreferences manually (not via Room)
- Entrypoint: `MainActivity` → `enableEdgeToEdge()` → `OriginBrowserApp(initialUrl)`

## Design System

- **Dark-only** theme in `ui/theme/`: hardcoded monochrome palette (`#0D0D0D` background, `#FFFFFF` text)
- Typography: **NType82** for headings (28/24/22sp), **Inter Variable** for body (12–14sp)
- Font resources: `ntype82_regular.otf` and `inter_variable.ttf` in `res/font/`
- Note: `assets/fonts/` contains an additional NType82 copy (`ntype82_regular.otf`); the canonical font is in `res/font/`

## WebView

- `WebViewScreen` owns a single WebView instance; loads URL via `AndroidView` interop
- Ad blocking: `AdBlocker.shouldBlock()` checks a static domain set, returned as empty `WebResourceResponse` in `shouldInterceptRequest`
- Desktop mode toggles user-agent string; forces WebView reload on toggle
- Stealth mode saves history/bookmarks but does **not** auto-clear — only "Clear browsing data" in settings calls `removeAllCookies` and `WebView.clearCache`
- External URLs (http/https) handled via deep link intent filter → `MainActivity.pendingUrl`

## Tests

- Only **placeholder** tests exist (`ExampleUnitTest`, `ExampleInstrumentedTest`)
- No real test infrastructure; add tests from scratch for any actual coverage

## Search Input Parsing

In `OriginBrowserApp.processSearchInput`:
- URLs with `http://` or `https://` → load as-is
- Strings with `.` and no spaces → prepend `https://`
- Otherwise → search via `SearchEngine` enum (Google / DuckDuckGo / Bing) or custom URL

## Key Constraints

- `minSdk = 29`, `targetSdk = 35`
- No CI workflows, no pre-commit hooks
- No Jetpack Navigation, no Hilt, no databinding

## Style Notes

- Kotlin code style: official (`kotlin.code.style=official`)
- No comments in code (avoid adding them)
