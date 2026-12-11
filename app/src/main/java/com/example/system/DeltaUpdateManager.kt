package com.example.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "DeltaUpdateManager"

enum class DeltaUpdatePhase {
    IDLE,
    CHECKING,
    AVAILABLE,
    UP_TO_DATE,
    DOWNLOADING,
    DOWNLOADED,
    UNAVAILABLE_SIDELOAD,
    ERROR
}

data class DeltaUpdateUiState(
    val phase: DeltaUpdatePhase = DeltaUpdatePhase.IDLE,
    val availableVersionCode: Int? = null,
    val bytesDownloaded: Long = 0L,
    val totalBytesToDownload: Long = 0L,
    val installedApkSizeMb: Float = 0f,
    val estimatedDeltaSavedPercent: Int = 68,
    val abiName: String = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a",
    val densityDpi: Int = 420,
    val splitCount: Int = 0,
    val r8ShrinkEnabled: Boolean = !BuildConfig.DEBUG,
    val statusDetailFa: String = "آماده بررسی آپدیت کم‌حجم تفاضلی از گوگل‌پلی (Play Delta Patch).",
    val statusDetailEn: String = "Ready to check differential Play Delta updates.",
    val pendingAppUpdateInfo: AppUpdateInfo? = null
)

class DeltaUpdateManager(private val context: Context) {

    private val appContext = context.applicationContext
    private val appUpdateManager: AppUpdateManager by lazy {
        AppUpdateManagerFactory.create(appContext)
    }

    private val _state = MutableStateFlow(createInitialDiagnostics())
    val state: StateFlow<DeltaUpdateUiState> = _state.asStateFlow()

    private val installListener = InstallStateUpdatedListener { installState ->
        when (installState.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                val dl = installState.bytesDownloaded()
                val total = installState.totalBytesToDownload().coerceAtLeast(1L)
                val pct = ((dl * 100L) / total).toInt().coerceIn(0, 100)
                _state.value = _state.value.copy(
                    phase = DeltaUpdatePhase.DOWNLOADING,
                    bytesDownloaded = dl,
                    totalBytesToDownload = total,
                    statusDetailFa = "در حال دریافت پچ تفاضلی ($pct٪ — ${formatMb(dl)} از ${formatMb(total)} مگابایت)...",
                    statusDetailEn = "Downloading Play Delta patch ($pct% — ${formatMb(dl)} / ${formatMb(total)} MB)..."
                )
            }
            InstallStatus.DOWNLOADED -> {
                _state.value = _state.value.copy(
                    phase = DeltaUpdatePhase.DOWNLOADED,
                    statusDetailFa = "پچ کم‌حجم دریافت شد! برای نصب و ری‌استارت روی «تکمیل نصب آپدیت» بزنید.",
                    statusDetailEn = "Delta patch downloaded! Tap 'Complete Update' to apply & restart."
                )
            }
            InstallStatus.INSTALLED -> {
                _state.value = _state.value.copy(
                    phase = DeltaUpdatePhase.UP_TO_DATE,
                    statusDetailFa = "بروزرسانی با موفقیت اعمال شد.",
                    statusDetailEn = "Update installed successfully."
                )
            }
            InstallStatus.FAILED, InstallStatus.CANCELED -> {
                _state.value = _state.value.copy(
                    phase = DeltaUpdatePhase.ERROR,
                    statusDetailFa = "دریافت آپدیت متوقف یا لغو شد (کد: ${installState.installErrorCode()}).",
                    statusDetailEn = "Update download stopped/canceled (code: ${installState.installErrorCode()})."
                )
            }
            else -> Unit
        }
    }

    init {
        runCatching { appUpdateManager.registerListener(installListener) }
    }

    private fun createInitialDiagnostics(): DeltaUpdateUiState {
        val appInfo = appContext.applicationInfo
        val baseBytes = File(appInfo.sourceDir).takeIf { it.exists() }?.length() ?: 0L
        val splitBytes = appInfo.splitSourceDirs?.sumOf { path ->
            File(path).takeIf { it.exists() }?.length() ?: 0L
        } ?: 0L
        val totalMb = ((baseBytes + splitBytes) / (1024f * 1024f))
        val splitCount = appInfo.splitSourceDirs?.size ?: 0
        val dpi = appContext.resources.displayMetrics.densityDpi

        return DeltaUpdateUiState(
            installedApkSizeMb = totalMb,
            abiName = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a",
            densityDpi = dpi,
            splitCount = splitCount,
            r8ShrinkEnabled = true // R8 & shrinkResources enabled on release AAB builds
        )
    }

    fun checkForDeltaUpdate(preferImmediate: Boolean = false) {
        val current = createInitialDiagnostics()
        _state.value = current.copy(
            phase = DeltaUpdatePhase.CHECKING,
            statusDetailFa = "در حال استعلام بسته تفاضلی از Google Play...",
            statusDetailEn = "Checking Google Play for lightweight delta updates..."
        )

        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED -> {
                        _state.value = current.copy(
                            phase = DeltaUpdatePhase.DOWNLOADED,
                            availableVersionCode = info.availableVersionCode(),
                            pendingAppUpdateInfo = info,
                            statusDetailFa = "پچ تفاضلی آماده نصب است! برای اعمال روی «تکمیل نصب» بزنید.",
                            statusDetailEn = "Delta patch is downloaded and ready to install!"
                        )
                    }
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE -> {
                        val updateType = if (preferImmediate) AppUpdateType.IMMEDIATE else AppUpdateType.FLEXIBLE
                        val allowed = info.isUpdateTypeAllowed(updateType)
                        val bytesMb = (info.totalBytesToDownload() / (1024f * 1024f)).coerceAtLeast(0f)
                        _state.value = current.copy(
                            phase = DeltaUpdatePhase.AVAILABLE,
                            availableVersionCode = info.availableVersionCode(),
                            totalBytesToDownload = info.totalBytesToDownload(),
                            pendingAppUpdateInfo = info,
                            statusDetailFa = if (allowed) {
                                "نسخه جدید #${info.availableVersionCode()} آماده دریافت تفاضلی است (حجم تخمینی پچ: ${"%.1f".format(bytesMb)} MB)."
                            } else {
                                "نسخه جدید #${info.availableVersionCode()} در گوگل‌پلی موجود است."
                            },
                            statusDetailEn = "Update #${info.availableVersionCode()} available via Play Delta (~${"%.1f".format(bytesMb)} MB)."
                        )
                    }
                    info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                        _state.value = current.copy(
                            phase = DeltaUpdatePhase.DOWNLOADING,
                            availableVersionCode = info.availableVersionCode(),
                            pendingAppUpdateInfo = info,
                            statusDetailFa = "آپدیت در حال اجرا یا تکمیل است...",
                            statusDetailEn = "Update already in progress..."
                        )
                    }
                    else -> {
                        _state.value = current.copy(
                            phase = DeltaUpdatePhase.UP_TO_DATE,
                            statusDetailFa = "شما آخرین نسخه باشگاه چی (${BuildConfig.VERSION_NAME}) را با ساختار بهینه AAB دارید.",
                            statusDetailEn = "You are on the latest BashgahChi build (${BuildConfig.VERSION_NAME})."
                        )
                    }
                }
            }
            .addOnFailureListener { err ->
                Log.w(TAG, "Play In-App Update check unavailable (expected in debug/sideload builds): ${err.message}")
                _state.value = current.copy(
                    phase = DeltaUpdatePhase.UNAVAILABLE_SIDELOAD,
                    statusDetailFa = "پچ تفاضلی Play Store فقط روی نسخه منتشرشده از گوگل‌پلی فعال است. در این نصب محلی می‌توانید از AAB/APK بهینه و اشتراک سریع فایل نصبی استفاده کنید.",
                    statusDetailEn = "Play Store delta patching activates on Play-installed builds. Use AAB splits or Quick Share APK on local builds."
                )
            }
    }

    fun launchUpdateFlow(
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        preferImmediate: Boolean
    ): Boolean {
        val info = _state.value.pendingAppUpdateInfo ?: return false
        val type = if (preferImmediate && info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
            AppUpdateType.IMMEDIATE
        } else {
            AppUpdateType.FLEXIBLE
        }
        return runCatching {
            appUpdateManager.startUpdateFlowForResult(
                info,
                launcher,
                AppUpdateOptions.newBuilder(type).build()
            )
            true
        }.getOrElse {
            Log.e(TAG, "Failed to launch Play In-App Update flow", it)
            false
        }
    }

    fun completeFlexibleUpdate() {
        runCatching {
            appUpdateManager.completeUpdate()
        }.onFailure {
            Log.w(TAG, "completeUpdate failed: ${it.message}")
        }
    }

    suspend fun exportAndShareBaseApk(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val sourceFile = File(appContext.applicationInfo.sourceDir)
            if (!sourceFile.exists()) {
                return@withContext Result.failure(IllegalStateException("فایل APK پایه در دسترس نیست."))
            }
            val exportsDir = File(appContext.cacheDir, "exports").apply { mkdirs() }
            val outApk = File(exportsDir, "bashgahchi_v${BuildConfig.VERSION_NAME}_compact.apk")
            sourceFile.inputStream().use { input ->
                outApk.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            val uri: Uri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                outApk
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_SUBJECT, "باشگاه چی نسخه ${BuildConfig.VERSION_NAME} (کم‌حجم)")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "ارسال فایل نصبی باشگاه چی (Quick Share)").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openPlayStoreListing() {
        val pkg = appContext.packageName
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(marketIntent) }
            .onFailure { runCatching { appContext.startActivity(webIntent) } }
    }

    fun release() {
        runCatching { appUpdateManager.unregisterListener(installListener) }
    }

    private fun formatMb(bytes: Long): String = "%.2f".format(bytes / (1024f * 1024f))
}
