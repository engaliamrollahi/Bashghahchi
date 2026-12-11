package com.example.system

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

object GymNotificationHelper {
    const val CHANNEL_WORKOUT = "gym_workout_reminders"
    const val CHANNEL_MEAL = "gym_meal_hydration"
    const val EXTRA_TITLE = "notif_title"
    const val EXTRA_BODY = "notif_body"
    const val EXTRA_ID = "notif_id"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val workoutChannel = NotificationChannel(
                CHANNEL_WORKOUT,
                "یادآور تمرین باشگاه",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "اعلان شروع تمرین، تایمر استراحت و پیگیری برنامه"
            }
            val mealChannel = NotificationChannel(
                CHANNEL_MEAL,
                "یادآور تغذیه و آب",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "یادآور وعده‌های غذایی، پروتئین و آبرسانی بدن"
            }
            nm.createNotificationChannel(workoutChannel)
            nm.createNotificationChannel(mealChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNow(
        context: Context,
        title: String,
        body: String,
        notificationId: Int = 1001,
        channelId: String = CHANNEL_WORKOUT
    ): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return false

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            true
        }.getOrDefault(false)
    }

    fun scheduleDailyReminder(context: Context, hour: Int, minute: Int, enabled: Boolean) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, GymReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, "وقت باشگاه رسیده قهرمان!")
            putExtra(EXTRA_BODY, "برنامه تمرین امروزت در باشگاه چی آماده است. ست‌ها رو ثبت کن و XP بگیر!")
            putExtra(EXTRA_ID, 2026)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            2026,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) {
            alarmManager.cancel(pi)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }
}

class GymReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val title = intent?.getStringExtra(GymNotificationHelper.EXTRA_TITLE) ?: "باشگاه چی"
        val body = intent?.getStringExtra(GymNotificationHelper.EXTRA_BODY) ?: "یادآور تمرین و تغذیه امروز!"
        val id = intent?.getIntExtra(GymNotificationHelper.EXTRA_ID, 2026) ?: 2026
        GymNotificationHelper.showNow(context, title, body, id)
    }
}
