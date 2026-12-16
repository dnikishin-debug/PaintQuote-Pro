# PaintQuote Pro v3.0 — Native Professional Edition

An offline Android application for DC Auto Painting, created with Kotlin, Jetpack Compose/Material 3, Room, DataStore, Android `PdfDocument`, `Bitmap`/`Canvas`, `FileProvider`, and the Storage Access Framework (SAF). Package: `com.paintquote.pro`; versionCode 30, versionName 3.0.0. Minimum Android API 26; target/compile API 35.

## Build from reproducible source

1. Install JDK 17, Android SDK platform 35 and Build Tools 35.x, Android Studio/Gradle 8.9, and network access to Google's Maven and Maven Central.
2. From this project directory run `gradle :app:assembleDebug :app:testDebugUnitTest`. Debug APK is `app/build/outputs/apk/debug/app-debug.apk` if compilation passes. Use `gradle :app:assembleRelease` for a release artifact (unsigned unless signing is configured).
3. To make an **in-place update**, use the **original owner-controlled** keystore `PaintQuote-Pro-release-identity.p12` with alias `paintquote_release`; verify the installed release certificate SHA-256 before distribution. Do not include the keystore or credentials in the source archive. The encrypted keystore was recovered separately, but its password was not available/verified in this environment, so this project does not automatically sign a release APK.
4. Install on a test device first using `adb install -r ...` if signature matches, and capture `adb logcat -b crash -d` after launch. Verify launch, editable defaults, Material calculations, PDF, JPEG Text/Email attachment, invoice history, backup and restore. Test on a Galaxy S24+ before describing startup as verified.

## Main features

- Five tabs: Home, Estimate, Jobs, Materials, More; five-stage estimator: Customer, Vehicle, Panels, Pricing, Finalize.
- Interactive selectable **schematic** car panels, four vehicle body types, three views, and a precise fallback panel list. Panel work modes: full refinish, blend, bodywork.
- Approved DC Auto Painting graphic, dark/light palettes, red/silver automotive theme.
- Hourly labor **$30** and material markup **0%** defaults, both editable. Other former v2.2 defaults preserved: primer $100/128 fl oz, hardener $55/32, reducer $50/128, clear $95/128, clear hardener $40/32, Bulldog $80/32; sandpaper $25, tape $20, masking $25, solvents $10, disposables $15, garage fee $50. Basecoat starts unknown and is priced **per job**, in Pricing.
- Material mixes: primer 4:1:2, basecoat 2:1, clearcoat 4:1. Prices for unknown ingredients are flagged as preliminary.
- Room stores immutable quote/invoice snapshots with monotonic estimate/invoice counters. Status updates and deletion by quote, individual invoice, or linked job. Deletion confirmation in UI.
- Native customer-only PDF and JPEG output, plus Android print UI; SAF PDF Save As; separate Text Quote and Email Quote share actions with JPEG streams.
- SAF JSON export/import of original `paintquote-pro-backup` schema 1 plus new optional tax setting, history counters, statuses, and appearance. Import **replaces** all current records only after confirmation. No network permission or backend.

## Existing data / migration

The previous app stored data under WebView localStorage keys `pqp-pref-v2`, `pqp-records-v21`, `pqp-status-v22`, `pqp-theme-v22`. Native Room cannot safely read the prior WebView origin in a new build automatically; this project instead reads exported **schema 1 JSON backups**. While the old app is accessible, export the backup to a separate file and restore using More → Restore backup JSON. Never uninstall the old app until an external backup is verified. If the old app crashes before export, the legacy data cannot be claimed migrated, and manual forensic recovery would require access to its private data on the device.

The original encrypted release keystore was located, but its password could not be verified; it is deliberately excluded from shared source files. APK updates cannot be guaranteed without the original private key even when the package ID stays the same. The Windows edition was not touched.

## Known limitations / verification

This is **build-ready source**, not a tested APK. The environment used to prepare it had Java 17 but no Android SDK, Gradle, adb, emulator or access to Android Maven/SDK downloads (HTTP 403). Compilation, device startup, in-place signature matching and actual messaging/email composition have **not** been tested. The four vehicle styles use simplified selectable zone illustrations, not OEM body diagrams. The Text and Email buttons use separate chooser prompts and extras; installed apps may present overlapping choices or ignore suggested recipients. User review/send is always required. The native JPEG generator uses fixed-width Canvas text, so long quote layouts need device-level rendering QA. PDFs paginate itemization; missing price warnings remain visible.
