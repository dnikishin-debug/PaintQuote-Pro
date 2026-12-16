PaintQuote Pro v3.0.1 — selector source replacement
=================================================

WHAT IS INCLUDED
  app/src/main/java/com/paintquote/pro/MainActivity.kt
  app/src/main/java/com/paintquote/pro/VehicleSelector.kt
  README_v3.0.1_UPGRADE.txt

This is a 2-file source overlay, NOT a complete Android project and NOT an APK.
The MainActivity file is derived from the pasted v3.0 source (including the
verticalScroll import and corrected nullable NumberEntry overload); other
project Kotlin/model/repository/pricing/build/resource files were NOT provided.
It is meant to be applied to your already-building v3.0 GitHub repository.

SAFE MANUAL GITHUB UPDATE
1. Before altering code, export a backup JSON from the currently installed app,
   keep your known-good APK, and in the private repository create a tag or
   release named v3.0-working from the last successful commit (or download
   its source as ZIP). Do not uninstall your current application.
2. In the existing GitHub repository, open Code > app > src > main > java >
   com > paintquote > pro. Check that MainActivity.kt at that location is the
   same baseline as your currently successful commit. If you made post-paste
   edits, diff and merge them instead of blindly overwriting them.
3. From that folder, use Add file > Upload files. Drop exactly these two *.kt
   files from this ZIP's app/src/main/java/com/paintquote/pro directory. Make
   sure MainActivity.kt is shown as a replacement and VehicleSelector.kt as
   a newly added file, both within the SAME package directory. Do not upload
   MainActivity_v30_reference.kt or patch_main.py or rename/move model files.
4. Commit directly to your existing working branch, e.g.
   "PaintQuote Pro v3.0.1 – restore interactive vehicle selector".
   If you prefer a rollback checkpoint, create and use a separate branch first.
5. GitHub > Actions > your EXISTING successful "Build PaintQuote Pro APK"
   workflow. Run workflow on the branch containing the new commit (or push if
   your workflow runs on every push). Do not replace .github/workflows,
   Gradle configuration, Android SDK settings, or signing files.
6. Check :app:compileDebugKotlin, :app:testDebugUnitTest (if configured), and
   :app:assembleDebug logs. A green workflow is a build test, NOT a phone test.
   If compilation fails, inspect the FIRST Kotlin compiler error; this archive
   cannot verify missing v3.0 files and APIs.
7. Download the APK from the run's Artifacts section. Check that applicationId
   and signing certificate match your existing installation before updating.
   Installing a differently signed APK may require uninstalling and losing
   app-local data; do NOT do that without an external backup. Prefer testing
   on a spare device or emulator before updating your working phone.

ON-PHONE ACCEPTANCE TEST (Galaxy S24+)
- Test portrait and landscape at normal and increased font/display size.
  Header, chips and list should scroll; vector uses an aspect-ratio viewbox.
- Test sedan, coupe, SUV, pickup and all top/driver/passenger/front/rear views.
- Tap a specific panel, confirm its name and green outline; tap blank outside
  the car to confirm no selection; select neighboring panels separately.
- Confirm driver and passenger left/right panels are DISTINCT rows and saved
  independently; check pickup bedside and tailgate and SUV liftgate.
- Change full (red), blend (blue), bodywork (orange) and confirm the color,
  material amounts, hours, panel contribution, and live estimate total.
- Save, reopen and change a quote; check customer history, invoice creation,
  PDF, SMS JPEG and email JPEG, backup export/restore and offline use.
- Confirm $30/hour and 0% markup from your persisted settings. These defaults
  are defined in missing Preferences/model files and were NOT changed here.

KNOWN LIMITATIONS
- The approved rendering image a_highly_detailed_dark_themed_0f61023eb7.png
  was not present in the provided attachments. UI is an approximation of the
  described metallic-dark/red-blue-orange-green design, not pixel-perfect.
- The private repository, app/src/main/java/com/paintquote/pro/ data classes,
  templates map, newPanel/applyMode definitions, Gradle build files and logo
  assets were unavailable; no real build or APK was produced. Names/preset
  support and runtime operation must be verified in the actual repository.
- For new vehicle-specific names not listed in the old templates map, the
  overlay passes the new name to newPanel. Existing preset data may not have
  a matching record. Confirm the default material amounts and labor hours
  for each new name before using the quote commercially; adjust the existing
  preset catalog if needed. No invented product pricing is introduced here.
- A displayed panel contribution is computed by subtracting totals with and
  without that panel; final quote totals continue using the original engine.
- Front/rear are stylized vector body views; no claim of CAD-grade geometry.

UNCHANGED CODE PATHS IN THE SUPPLIED MAIN ACTIVITY
- DocumentMaker.shareJpeg (both SMS and email), DocumentMaker.pdf,
  repository records/backup/save/invoice flows and Pricing.compute.
- Windows version untouched.
