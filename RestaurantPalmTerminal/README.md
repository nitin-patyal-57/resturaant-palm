# Palm Pay Terminal — Android Studio Project

A fresh, native Android app (Kotlin + Jetpack Compose) implementing:

- Full-screen, edge-to-edge layout — no black system-bar border, adapts to any
  device size or orientation automatically.
- Home screen: UPI payment placeholder + a palm-scan illustration and "Scan
  Palm to Pay" button.
- First-time palm scan → **Register** screen (Name + Phone).
- Returning palm scan → straight to **Payment Success**.
- No third-party branding anywhere (no KFC/McDonald's/Paytm marks) — this is
  built clean from scratch.

## Why this is source code, not a compiled .apk

This sandbox can't reach Google's Maven repo or the Android SDK components
Gradle needs to build an Android app, so I can't compile a working .apk here.
What you're getting instead is a **complete, ready-to-build Android Studio
project** — open it, hit Run, and Android Studio (with your local SDK) will
produce the APK in seconds.

### To open and build:
1. Open Android Studio → **Open** → select the `RestaurantPalmTerminal` folder.
2. Let it sync (it'll auto-generate the Gradle wrapper if prompted — click
   "OK"/"Trust Project").
3. Click **Run**, or **Build → Build Bundle(s)/APK(s) → Build APK(s)**.

## Where to wire in your PalmID module

Everything funnels through one file:
`app/src/main/java/com/palmterminal/app/palmscan/PalmScanProvider.kt`

It defines a `PalmScanProvider` interface with a single `startScan()` method
that reports back `NewUser`, `KnownUser`, `Failed`, or `Cancelled`. Right now
`MainActivity.kt` uses `StubPalmScanProvider()` (a fake that always reports
"new user", so you can click through the whole app without hardware).

Two ways to swap in your real PalmID project — full instructions are in the
comments at the top of `PalmScanProvider.kt`:
- **As a Gradle module** (recommended): add it via `settings.gradle.kts`,
  implement `PalmScanProvider` with your real CameraX/MediaPipe/TFLite logic.
- **As a separate launched Activity**, if you'd rather keep it a standalone
  app/module.

No other file needs to change — Home/Register/Success screens only depend on
the interface, not on how the scan actually happens.

## UPI payment (currently a placeholder)

`HomeScreen.kt` → `UpiPlaceholderCard()` currently shows a static "UPI QR
(placeholder)" box. When you're ready to make it real, generate an actual UPI
deep-link QR from a string like:

```
upi://pay?pa=<your-VPA>&pn=<payee-name>&am=<amount>&cu=INR
```

(e.g. with the `zxing` or `qrgenerator` library) and swap it into that box —
everything else stays the same.

## Data storage

`data/UserRepository.kt` stores registered users (palmId → Name, Phone)
locally via SharedPreferences/JSON so the whole flow works fully offline out
of the box. Swap its three methods for real database/API calls whenever
you're ready — no UI code needs to change.

## Project structure

```
app/src/main/java/com/palmterminal/app/
  MainActivity.kt              - navigation graph, edge-to-edge setup
  palmscan/PalmScanProvider.kt - << your integration point
  data/UserRepository.kt       - local Name/Phone storage per palmId
  ui/screens/HomeScreen.kt     - UPI placeholder + palm scan CTA
  ui/screens/RegisterScreen.kt - first-time Name + Phone form
  ui/screens/PaymentSuccessScreen.kt
  ui/theme/                    - colors, typography
```
