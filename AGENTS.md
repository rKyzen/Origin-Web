# Origin Web — Agent Guide

## Build

- **Single module**, AGP 9.3.1, Gradle 9.6.1, Kotlin 2.4.10, Compose BOM 2026.06.01
- Version catalog: `gradle/libs.versions.toml`
- AGP 9 has built-in Kotlin support — `kotlin-android` plugin is **not** used (removed); `compose-compiler` and `ksp` plugins still required
- Room KSP codegen: run `./gradlew :app:kspDebugKotlin` explicitly if Room symbols aren't resolving
- Release builds have `isMinifyEnabled = false`; `app/src/main/keepRules/rules.keep` is empty
- Gradle configuration cache is **disabled** in `gradle.properties`

## Commands

| Action | Command |
|--------|---------|
| Build debug | `./gradlew assembleDebug` |
| Unit tests | `./gradlew test` |
| Instrumented tests | `./gradlew connectedAndroidTest` |
| Lint | `./gradlew lint` |

Gradle only — no Makefile or task runner.

## Architecture

- Package `com.origin.browser` with flat sub-packages: `data/model`, `data/db` (+ `dao/`, `entity/`), `data/adblock`, `ui/theme`, `ui/components`, `ui/screens`
- No Hilt/Dagger — manual DI via `remember` composables in `OriginBrowserApp.kt`
- No ViewModel — state lives in `OriginBrowserApp.kt`, passed as lambdas down to screens
- No Jetpack Navigation — boolean flags control overlay screens; `BackHandler` dismisses them
- Settings + tab persistence use `SharedPreferences` ("origin_prefs"); history & bookmarks use Room (`origin_browser_db`, `exportSchema = false`)
- Tab state serialized to SharedPreferences manually (not via Room), using indexed keys (`tab_id_$i`, `tab_url_$i`, `tab_title_$i`)
- Entrypoint: `MainActivity` → `enableEdgeToEdge()` → `OriginBrowserTheme` → `OriginBrowserApp(initialUrl)`
- External URLs (http/https) via deep link intent filter → `MainActivity.pendingUrl` (cross-activity `mutableStateOf`)

## Design System

- **Dark-only** theme in `ui/theme/`: hardcoded monochrome palette (`#0D0D0D` background, `#FFFFFF` text)
- Typography: **NType82** for headings, **Inter Variable** for body
- Font resources: `res/font/ntype82_regular.otf` and `res/font/inter_variable.ttf`; `assets/fonts/` has a duplicate copy

## WebView

- `WebViewScreen` owns a single WebView instance via `AndroidView` factory; uses `lastRequestedUrl` guard to avoid duplicate loads
- Ad blocking: `AdBlocker.shouldBlock()` checks a static domain set via subdomain-walking, returns empty `WebResourceResponse` in `shouldInterceptRequest`
- Desktop mode toggles user-agent string; forces WebView reload on toggle
- Stealth mode saves history/bookmarks but does **not** auto-clear — only "Clear browsing data" in settings calls `removeAllCookies` and `WebView.clearCache`
- Fullscreen video supported via `WebChromeClient` custom view callbacks
- Find-in-page via `findAllAsync` / `findNext`

## Search Input Parsing

In `OriginBrowserApp.processSearchInput`:
- URLs with `http://` or `https://` → load as-is
- Strings with `.` and no spaces → prepend `https://`
- Otherwise → search via `SearchEngine` enum (Google / DuckDuckGo / Bing) or custom URL (`%s` placeholder)

## Tests

- Only **placeholder** tests exist (`ExampleUnitTest`, `ExampleInstrumentedTest`)
- No real test infrastructure; add from scratch for any actual coverage

## Key Constraints

- `minSdk = 29`, `targetSdk = 37`, `compileSdk = 37`
- No CI workflows, no pre-commit hooks
- No Jetpack Navigation, no Hilt, no databinding

## Style

- `kotlin.code.style=official`
- No comments in code (avoid adding them)
