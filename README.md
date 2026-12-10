# Auto Video Controller

Offline Android controller for a user-authorized PixelLab → InShot workflow. This app does **not** render video, copy user media, use a database, contact a server, or request `INTERNET`/broad storage permissions.

## Current implementation

- Compose dashboard with JSON/CSV import validation (4–100 rows), SAF multi-PNG selection, in-memory filename/order matching, preview, progress, pause/stop entry points, and session clearing.
- `AccessibilityService` disabled by default, explicit setup route, package allowlist for PixelLab/InShot plus approved file picker surfaces, safe foreground check before every action, accessible-node lookup before calibrated gestures, bounded retries/timeouts, and a stop path.
- In-memory calibration action editor for accessible click, editable text field, and coordinate tap actions. Workflows use user-created actions and stop to request manual confirmation rather than guessing screens.
- PixelLab batches records in groups of four and InShot uses the installed app's editing/export screens. The controller never overwrites the master template by itself, bypasses ads/watermarks/paywalls, or touches sensitive screens.

## Known limits / manual fallbacks

PixelLab and InShot UI selectors differ by installed version and template. Calibrate and test one operation on the actual phone before a batch. Icon replacement requires target-specific picker actions and may need manual completion. The file picker URI selection is held only in memory; this version does not persist URI grants. If an expected control is not accessible or an export completion signal cannot be verified, automation pauses instead of tapping blindly.

## Build

Open this folder in Android Studio (JDK 17 / Android SDK 35), allow Gradle to provision its wrapper, then run `assembleDebug`. Connect the Vivo V30, enable the service manually from Android Accessibility settings, and test with four records first.

No APK is committed because the local workspace did not contain a Gradle installation or Android SDK at implementation time.
