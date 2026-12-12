package com.example.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class HealthAppTarget(
    val packageName: String,
    val labelFa: String,
    val labelEn: String,
    val isInstalled: Boolean
)

data class PdfRenderResult(
    val fileName: String,
    val pageCount: Int,
    val bitmaps: List<Bitmap>
)

class HealthAndPdfManager(private val context: Context) {

    fun observeStepCounter(): Flow<Int> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (sensorManager == null || stepSensor == null) {
            trySend(0)
            close()
            return@callbackFlow
        }
        var baseline = -1f
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val total = event?.values?.firstOrNull() ?: return
                if (baseline < 0f) baseline = total
                val sessionSteps = (total - baseline).toInt().coerceAtLeast(0)
                trySend(sessionSteps)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_UI)
        awaitClose { sensorManager.unregisterListener(listener) }
    }

    fun hasStepSensor(): Boolean {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        return sm?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null
    }

    fun detectHealthApps(): List<HealthAppTarget> {
        val candidates = listOf(
            Triple("com.google.android.apps.fitness", "گوگل فیت (Google Fit)", "Google Fit"),
            Triple("com.google.android.apps.healthdata", "Health Connect اندروید", "Android Health Connect"),
            Triple("com.samsung.android.app.shealth", "سامسونگ هلث", "Samsung Health"),
            Triple("com.xiaomi.hm.health", "زپ لایف / شیائومی", "Zepp Life / Mi Fit"),
            Triple("com.garmin.android.apps.connectmobile", "گارمین کانکت", "Garmin Connect"),
            Triple("com.huawei.health", "هواوی هلث", "Huawei Health")
        )
        return candidates.map { (pkg, fa, en) ->
            val installed = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.packageManager.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getPackageInfo(pkg, 0)
                }
                true
            }.getOrDefault(false)
            HealthAppTarget(pkg, fa, en, installed)
        }
    }

    fun launchHealthAppOrSettings(packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            return true
        }
        if (packageName == "com.google.android.apps.healthdata") {
            val hcIntent = Intent("androidx.health.ACTION_HEALTH_CONNECT_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (hcIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(hcIntent)
                return true
            }
        }
        return false
    }

    suspend fun renderPdfFromUri(uri: Uri, maxPages: Int = 4): Result<PdfRenderResult> = withContext(Dispatchers.IO) {
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            val name = queryFileName(uri) ?: "workout_plan.pdf"
            pfd = context.contentResolver.openFileDescriptor(uri, "r")
                ?: return@withContext Result.failure(IllegalStateException("دسترسی به فایل PDF ممکن نشد."))
            renderer = PdfRenderer(pfd)
            val totalPages = renderer.pageCount
            if (totalPages == 0) {
                return@withContext Result.failure(IllegalStateException("فایل PDF خالی است."))
            }
            val pagesToRender = totalPages.coerceAtMost(maxPages)
            val bitmaps = mutableListOf<Bitmap>()
            for (i in 0 until pagesToRender) {
                renderer.openPage(i).use { page ->
                    val targetW = 896
                    val scale = targetW.toFloat() / page.width.coerceAtLeast(1)
                    val targetH = (page.height * scale).toInt().coerceIn(360, 1440)
                    val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmaps.add(bmp)
                }
            }
            Result.success(PdfRenderResult(name, totalPages, bitmaps))
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { renderer?.close() }
            runCatching { pfd?.close() }
        }
    }

    suspend fun decodeImageBitmapsFromUris(uris: List<Uri>, maxImages: Int = 5): Result<List<Bitmap>> =
        withContext(Dispatchers.IO) {
            try {
                val bitmaps = mutableListOf<Bitmap>()
                uris.take(maxImages).forEach { uri ->
                    val decoded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
                        android.graphics.ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                            val maxEdge = maxOf(info.size.width, info.size.height).coerceAtLeast(1)
                            if (maxEdge > 1024) {
                                val ratio = 1024f / maxEdge
                                decoder.setTargetSize(
                                    (info.size.width * ratio).toInt().coerceAtLeast(1),
                                    (info.size.height * ratio).toInt().coerceAtLeast(1)
                                )
                            }
                            decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                        }
                    } else {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            android.graphics.BitmapFactory.decodeStream(stream)
                        }
                    }
                    if (decoded != null) {
                        val maxSide = maxOf(decoded.width, decoded.height)
                        val scaled = if (maxSide > 1024) {
                            val ratio = 1024f / maxSide
                            Bitmap.createScaledBitmap(
                                decoded,
                                (decoded.width * ratio).toInt().coerceAtLeast(1),
                                (decoded.height * ratio).toInt().coerceAtLeast(1),
                                true
                            )
                        } else {
                            decoded
                        }
                        bitmaps.add(scaled)
                    }
                }
                if (bitmaps.isEmpty()) {
                    Result.failure(IllegalStateException("تصویر انتخاب‌شده قابل خواندن نیست."))
                } else {
                    Result.success(bitmaps)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun generateSampleWorkoutPdf(): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val pdfFile = File(dir, "bashgahchi_sample_plan.pdf")
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas
            val titlePaint = Paint().apply {
                color = Color.rgb(21, 101, 192)
                textSize = 22f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.BLACK
                textSize = 14f
            }
            canvas.drawText("BashgahChi Sample 3-Day Hypertrophy Plan", 40f, 60f, titlePaint)
            val lines = listOf(
                "Day 1 - Chest & Triceps (Push) - 55 min",
                "1. Barbell Bench Press: 4 sets x 10 reps (Rest 90s)",
                "2. Incline Dumbbell Press: 4 sets x 12 reps",
                "3. Pec Deck Fly: 3 sets x 15 reps",
                "4. Tricep Rope Pushdown: 4 sets x 12 reps",
                "",
                "Day 2 - Back & Biceps (Pull) - 50 min",
                "1. Wide-Grip Lat Pulldown: 4 sets x 12 reps",
                "2. Barbell Bent-Over Row: 4 sets x 10 reps",
                "3. Single-Arm Dumbbell Row: 3 sets x 12 reps",
                "4. Barbell Bicep Curl: 4 sets x 10 reps",
                "",
                "Day 3 - Legs & Core - 60 min",
                "1. Barbell Back Squat: 4 sets x 8 reps",
                "2. Leg Press Machine: 4 sets x 12 reps",
                "3. Walking Lunges: 3 sets x 20 steps",
                "4. Forearm Plank: 3 sets x 60 seconds"
            )
            var y = 110f
            lines.forEach { line ->
                canvas.drawText(line, 40f, y, bodyPaint)
                y += 28f
            }
            doc.finishPage(page)
            FileOutputStream(pdfFile).use { doc.writeTo(it) }
            doc.close()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
            Result.success(uri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun copyFontToInternalStorage(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val fileName = queryFileName(uri) ?: "custom_font.ttf"
            val ext = if (fileName.lowercase().endsWith(".otf")) ".otf" else ".ttf"
            val dest = File(context.filesDir, "custom_user_font$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IllegalStateException("فایل فونت قابل خواندن نیست."))
            Result.success(dest.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareTextOrExport(subject: String, textBody: String, fileName: String? = null) {
        if (fileName != null) {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(dir, fileName)
            outFile.writeText(textBody)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, subject).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } else {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, textBody)
            }
            val chooser = Intent.createChooser(shareIntent, subject).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    private fun queryFileName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        }.getOrNull()
    }
}
