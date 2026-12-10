package uk.tsundokus.features.orders.presentation.reminders

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import uk.tsundokus.core.domain.preferences.ReminderCategory
import uk.tsundokus.core.presentation.notifications.channelId
import uk.tsundokus.core.presentation.notifications.ensureReminderChannels
import uk.tsundokus.features.orders.presentation.R

class ReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        // Permission can be taken back in the system settings after the reminder was scheduled.
        if (!canNotify()) return Result.success()
        val id = inputData.getString(KEY_ID) ?: return Result.success()
        ensureReminderChannels(applicationContext)
        // Work queued before reminders had categories carries none.
        val category =
            inputData.getString(KEY_CATEGORY)?.let { name ->
                ReminderCategory.entries.firstOrNull { it.name == name }
            }
                ?: ReminderCategory.OVERDUE
        val notification =
            NotificationCompat
                .Builder(applicationContext, category.channelId)
                .setSmallIcon(R.drawable.ic_reminder)
                .setContentTitle(inputData.getString(KEY_TITLE))
                .setContentText(inputData.getString(KEY_BODY))
                .setStyle(NotificationCompat.BigTextStyle().bigText(inputData.getString(KEY_BODY)))
                .setContentIntent(openOrder(id, inputData.getString(KEY_DEEP_LINK)))
                .setAutoCancel(true)
                .build()
        NotificationManagerCompat.from(applicationContext).notify(id.hashCode(), notification)
        return Result.success()
    }

    private fun canNotify(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun openOrder(
        id: String,
        deepLink: String?,
    ): PendingIntent? {
        val launch =
            applicationContext.packageManager.getLaunchIntentForPackage(applicationContext.packageName)
                ?: return null
        deepLink?.let { launch.data = Uri.parse(it) }
        return PendingIntent.getActivity(
            applicationContext,
            id.hashCode(),
            launch,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    companion object {
        const val KEY_ID = "id"
        const val KEY_TITLE = "title"
        const val KEY_BODY = "body"
        const val KEY_DEEP_LINK = "deepLink"
        const val KEY_CATEGORY = "category"
    }
}
