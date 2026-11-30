package net.k1lllagt.numerology.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import net.k1lllagt.numerology.R
import net.k1lllagt.numerology.engine.NumerologyCalculator
import net.k1lllagt.numerology.engine.reduce
import java.time.LocalDate
import java.util.concurrent.TimeUnit

private const val CHANNEL_ID   = "numeris_daily"
private const val WORK_NAME    = "numeris_daily_number"
private const val NOTIF_ID     = 1001

class DailyNumberWorker(
    private val context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now()
        // Universal day (sum of month + day + year digits) — usable without a birth date
        val pDay = try {
            reduce(today.monthValue + today.dayOfMonth + today.year)
        } catch (_: Exception) { return Result.success() }

        ensureChannel()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Your personal day: $pDay")
            .setContentText("Open Numeris to see what it means for today.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        nm.notify(NOTIF_ID, notif)
        return Result.success()
    }

    private fun ensureChannel() {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return
        val ch = NotificationChannel(CHANNEL_ID, "Daily number", NotificationManager.IMPORTANCE_DEFAULT)
        ch.description = "Your personal numerology number for today"
        nm.createNotificationChannel(ch)
    }
}

fun scheduleDailyNotification(context: Context, hour: Int = 8) {
    val now       = LocalDate.now().atStartOfDay().plusHours(hour.toLong())
    val delayMs   = java.time.Duration.between(java.time.LocalDateTime.now(), now).toMillis()
    val initialDelay = if (delayMs > 0) delayMs else delayMs + TimeUnit.DAYS.toMillis(1)

    val request = PeriodicWorkRequestBuilder<DailyNumberWorker>(1, TimeUnit.DAYS)
        .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
        .build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        WORK_NAME,
        ExistingPeriodicWorkPolicy.UPDATE,
        request,
    )
}

fun cancelDailyNotification(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
}
