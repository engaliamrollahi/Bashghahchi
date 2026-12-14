package com.example.firebase

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val TAG = "AppCheckInit"

// App Check contract keys. These strings are defined by the Firebase SDK and
// the runtime harness, so do not rename them.
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

@Volatile
private var activeProviderLabel: String = "UNINITIALIZED"

@Volatile
private var lastAppCheckDiagnostic: String? = null

fun getActiveAppCheckProviderLabel(): String = activeProviderLabel

fun getLastAppCheckDiagnostic(): String? = lastAppCheckDiagnostic

private fun resolveRecaptchaSiteKey(context: Context): String? {
    val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
    val byName = if (resId != 0) runCatching { context.getString(resId) }.getOrNull() else null
    if (!byName.isNullOrBlank()) return byName.trim()
    // Direct R.string fallback also prevents R8 resource shrinking from removing the key.
    return runCatching { context.getString(R.string.recaptcha_site_key) }.getOrNull()?.trim()?.takeIf { it.isNotBlank() }
}

private fun hasPlayServices(context: Context): Boolean = runCatching {
    GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
}.getOrDefault(false)

private fun isProbablyEmulator(): Boolean {
    val fp = Build.FINGERPRINT.lowercase()
    val model = Build.MODEL.lowercase()
    return fp.startsWith("generic") || fp.startsWith("unknown") ||
        model.contains("emulator") || model.contains("sdk_gphone") ||
        Build.HARDWARE.contains("goldfish") || Build.HARDWARE.contains("ranchu")
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val siteKey = resolveRecaptchaSiteKey(context)

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val prefs = context.getSharedPreferences(
                "$DEBUG_STORE_PREFIX$persistenceKey",
                Context.MODE_PRIVATE
            )

            if (!debugToken.isNullOrEmpty()) {
                // CRITICAL: MUST use commit() instead of apply() so the secret is written
                // synchronously before DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                activeProviderLabel = "Debug (Intent Token)"
                lastAppCheckDiagnostic = null
                Log.d(TAG, "App Check debug secret configured from Intent and DebugAppCheckProviderFactory installed.")
            } else {
                val savedDebugSecret = prefs.getString(DEBUG_SECRET_KEY, null)
                if (!savedDebugSecret.isNullOrEmpty()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                    )
                    activeProviderLabel = "Debug (Stored Secret)"
                    lastAppCheckDiagnostic = null
                    Log.d(TAG, "DebugAppCheckProviderFactory installed using persisted debug secret.")
                } else if (!siteKey.isNullOrBlank() && (hasPlayServices(context) || !isProbablyEmulator())) {
                    // Sideloaded Debug APK on a real phone without an AI Studio launch intent:
                    // use reCAPTCHA Enterprise so Play Services devices obtain a valid token
                    // instead of generating an unregistered random Debug UUID.
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey),
                        true
                    )
                    activeProviderLabel = "reCAPTCHA Enterprise (Debug Device Fallback)"
                    lastAppCheckDiagnostic = null
                    Log.d(TAG, "No debug token provided; installed RecaptchaAppCheckProviderFactory.")
                } else {
                    Log.w(TAG, "No debug token found in Intent extra and reCAPTCHA unavailable; installing DebugAppCheckProviderFactory.")
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                    )
                    activeProviderLabel = "Debug (Unregistered)"
                }
            }
        } else {
            if (!siteKey.isNullOrBlank()) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey),
                    true
                )
                activeProviderLabel = "reCAPTCHA Enterprise (Release)"
                lastAppCheckDiagnostic = null
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
            } else {
                activeProviderLabel = "Missing Site Key"
                lastAppCheckDiagnostic = "recaptcha_site_key string resource not found or blank."
                Log.e(TAG, "recaptcha_site_key string resource not found or blank in package.")
            }
        }
    } catch (e: Exception) {
        lastAppCheckDiagnostic = e.localizedMessage ?: e.javaClass.simpleName
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

/**
 * Ensures a valid App Check token is available before calling Firebase AI.
 * If RecaptchaAppCheckProvider cached a failed startup client (e.g. cold launch before VPN/internet),
 * re-installs a fresh RecaptchaAppCheckProviderFactory and retries once.
 */
suspend fun ensureValidAppCheckToken(context: Context?, forceRefresh: Boolean = false): Boolean {
    val appCheck = runCatching { FirebaseAppCheck.getInstance() }.getOrNull() ?: return false
    val firstAttempt = withTimeoutOrNull(12_000L) {
        runCatching { appCheck.getAppCheckToken(forceRefresh).awaitTask() }
    }
    if (firstAttempt != null && firstAttempt.isSuccess) {
        val token = firstAttempt.getOrNull()?.token.orEmpty()
        if (token.isNotBlank()) {
            lastAppCheckDiagnostic = null
            return true
        }
    }

    val firstErr = firstAttempt?.exceptionOrNull()
    lastAppCheckDiagnostic = firstErr?.localizedMessage ?: "Timed out fetching App Check token"
    Log.w(TAG, "App Check token check failed ($activeProviderLabel): $lastAppCheckDiagnostic", firstErr)

    if (context != null) {
        val siteKey = resolveRecaptchaSiteKey(context)
        val shouldRetryRecaptcha = !siteKey.isNullOrBlank() &&
            (!BuildConfig.DEBUG || activeProviderLabel.contains("reCAPTCHA") || activeProviderLabel.contains("Unregistered"))
        if (shouldRetryRecaptcha) {
            return runCatching {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey),
                    true
                )
                activeProviderLabel = if (BuildConfig.DEBUG) "reCAPTCHA Enterprise (Refreshed)" else "reCAPTCHA Enterprise (Release Refreshed)"
                val retry = withTimeoutOrNull(12_000L) {
                    appCheck.getAppCheckToken(true).awaitTask()
                }
                val ok = !retry?.token.isNullOrBlank()
                if (ok) lastAppCheckDiagnostic = null
                ok
            }.onFailure { err ->
                lastAppCheckDiagnostic = err.localizedMessage ?: err.javaClass.simpleName
                Log.e(TAG, "App Check reCAPTCHA refresh retry failed", err)
            }.getOrDefault(false)
        }
    }
    return false
}

private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        if (!cont.isActive) return@addOnCompleteListener
        if (task.isSuccessful) {
            cont.resume(task.result)
        } else {
            cont.resumeWithException(task.exception ?: IllegalStateException("Task failed without exception"))
        }
    }
}
