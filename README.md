# PhotoClean Assistant

Smart duplicate scanner for Google Photos that keeps families in control of their memories. This project focuses on a trust-first Android experience that analyzes metadata and thumbnails, highlights the best-quality photo in each duplicate cluster, and assists users in cleaning up storage without ever performing risky background deletions.

## App Goals
- Detect and surface duplicate and near-duplicate media inside Google Photos using metadata, file traits, and lightweight visual similarity scoring.
- Provide anxiety-free cleanup by explaining every action, defaulting to the safest recommendation, and handing final deletion back to Google Photos.
- Deliver long-term value through prevention tips, WhatsApp hygiene checks, and duplicate warnings for future uploads.

## Navigation Map
```
Splash / Trust Screen
`-- Google OAuth
    `-- Dashboard
         |-- Scan Configuration
         |-- Scanning Progress
         |-- Duplicate Clusters
         |     `-- Full Preview Compare
         |-- Cleanup Assistant
         |-- Prevention
         `-- Settings & History
```

## Core Modules
- `auth`: Google OAuth & scope explanation (metadata + thumbnails only).
- `scan`: Rule-based + AI similarity pipeline including progress tracking.
- `clusters`: Duplicate group inspection, manual overrides, and Google Photos deep-links.
- `cleanup`: Assisted delete workflow with history tracking and prevention logic.
- `settings`: Preferences, exclusions, cache reset, and export tools.

## Initial Deliverables
- Detailed UI/UX wireframes for each screen, optimized for quick review flows.
- Product positioning & monetization notes to keep the build commercially grounded.
- Technical notes capturing API constraints, safety messaging, and future roadmap.

## Next Steps
1. Flesh out the UI/UX assets (`docs/ui-ux.md`).
2. Capture productization strategy (`docs/productization.md`).
3. Initialize the Android project (Kotlin, Jetpack Compose) aligning to these specs. (done)
4. Wire Google OAuth + Photos API for metadata scopes.
5. Implement scan pipeline + persistence + cleanup export.

## Development Setup
Prereqs: Android Studio Ladybug+ (or IntelliJ w/ Android plugin), JDK 17.

```bash
# from repo root
./gradlew :app:assembleDebug   # build APK
./gradlew :app:test            # unit tests
./gradlew :app:connectedDebugAndroidTest  # instrumentation (device/emulator)
```

Project entry point: `app/src/main/java/com/photocleanassistant/MainActivity.kt`. UI is Compose-first with navigation defined in `PhotoCleanApp.kt`. Mock data lives in `ui/state/PhotoCleanState.kt` so we can validate layouts before wiring live services.

## Web Demo + Playwright Tests
A lightweight marketing/demo snapshot lives at `docs/demo/index.html` so we can showcase the experience without running the Android build. Playwright regression tests (`tests/demo.spec.ts`) cover the hero content plus interactive cleanup and scan simulation widgets.

```bash
npm install
npm run test:e2e         # headless across Chromium/Firefox/WebKit
npm run test:e2e:headed  # useful while authoring new scenarios
```
