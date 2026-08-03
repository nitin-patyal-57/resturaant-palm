package com.palmterminal.app.palmscan

/**
 * ============================================================================
 *  INTEGRATION POINT — this is the ONLY place you need to touch to wire in
 *  your real PalmID module (CameraX / MediaPipe / TFLite). Nothing else in
 *  this app needs to change.
 * ============================================================================
 *
 * Contract:
 *   - Call startScan() when the user taps "Scan Palm to Pay".
 *   - When your PalmID pipeline finishes matching against its local/enrolled
 *     templates, report back exactly one of:
 *       PalmScanResult.NewUser(palmId)     -> palm print not recognized yet
 *       PalmScanResult.KnownUser(palmId)   -> palm print matched an existing record
 *       PalmScanResult.Failed(reason)      -> scan failed / no hand detected / timeout
 *       PalmScanResult.Cancelled           -> user backed out
 *
 * How to swap in your real module (two supported approaches):
 *
 *  A) As a Gradle module (preferred):
 *     1. In settings.gradle.kts, include(":palmid") and point projectDir at
 *        your PalmID project's app module.
 *     2. In app/build.gradle.kts, add implementation(project(":palmid")).
 *     3. Replace StubPalmScanProvider below with a class that calls your
 *        actual enrollment/matching classes and forwards their result here.
 *
 *  B) As a launched Activity (if PalmID stays a separate app/module you don't
 *     want to merge):
 *     Launch your PalmID activity with registerForActivityResult(), and map
 *     whatever it returns (e.g. a palmId extra + a "isNewEnrollment" boolean)
 *     into a PalmScanResult in the callback.
 *
 * Nothing in HomeScreen, RegisterScreen, or PaymentSuccessScreen needs to
 * change either way — they only depend on this interface.
 */
sealed class PalmScanResult {
    data class NewUser(val palmId: String) : PalmScanResult()
    data class KnownUser(val palmId: String) : PalmScanResult()
    data class Failed(val reason: String) : PalmScanResult()
    object Cancelled : PalmScanResult()
}

interface PalmScanProvider {
    fun startScan(onResult: (PalmScanResult) -> Unit)
}

/**
 * TEMPORARY stand-in so the app is fully runnable/demoable before your real
 * PalmID module is wired in. Delete this once you plug in the real one.
 * The Home screen exposes two buttons ("Simulate: New palm" / "Simulate:
 * Known palm") wired to this, purely so you can click through the whole
 * flow (register -> payment success) without hardware.
 */
class StubPalmScanProvider : PalmScanProvider {
    override fun startScan(onResult: (PalmScanResult) -> Unit) {
        // Real implementation will replace this whole body with a call into
        // your CameraX/MediaPipe/TFLite pipeline.
        onResult(PalmScanResult.NewUser(palmId = "stub-palm-id"))
    }
}
