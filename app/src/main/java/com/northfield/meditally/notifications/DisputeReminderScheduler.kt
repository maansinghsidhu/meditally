package com.northfield.meditally.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.northfield.meditally.MainActivity
import com.northfield.meditally.R
import com.northfield.meditally.data.db.MediTallyDatabase
import com.northfield.meditally.domain.MoneyCents
import com.northfield.meditally.domain.ReconciliationAuditEngine
import java.util.concurrent.TimeUnit

object DisputeReminderScheduler {
    const val CHANNEL_ID = "meditally_dispute_windows"
    const val EXTRA_CLAIM_ID = "extra_claim_id"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val ACTION_MARK_DISPUTED = "com.northfield.meditally.ACTION_MARK_DISPUTED"
    const val ACTION_SNOOZE_7D = "com.northfield.meditally.ACTION_SNOOZE_7D"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleFollowUpWindow(
        context: Context,
        claimId: String,
        delayDays: Long = 30L,
    ) {
        val data = Data.Builder()
            .putString(EXTRA_CLAIM_ID, claimId)
            .build()
        val request = OneTimeWorkRequestBuilder<DisputeReminderWorker>()
            .setInitialDelay(delayDays.coerceAtLeast(1L), TimeUnit.DAYS)
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "dispute-followup-$claimId",
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    fun showDisputeNotificationNow(
        context: Context,
        claimId: String,
        claimTitle: String,
        overchargeCents: Long,
    ): Boolean {
        ensureChannel(context)
        val notificationId = (claimId.hashCode() and 0x7FFFFFFF).coerceAtLeast(1001)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_CLAIM_ID, claimId)
        }
        val openPending = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val markIntent = Intent(context, DisputeNotificationReceiver::class.java).apply {
            action = ACTION_MARK_DISPUTED
            putExtra(EXTRA_CLAIM_ID, claimId)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val markPending = PendingIntent.getBroadcast(
            context,
            notificationId + 1,
            markIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val snoozeIntent = Intent(context, DisputeNotificationReceiver::class.java).apply {
            action = ACTION_SNOOZE_7D
            putExtra(EXTRA_CLAIM_ID, claimId)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context,
            notificationId + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_meditally_stat)
            .setContentTitle("Dispute Follow-Up: $claimTitle")
            .setContentText("30-day billing audit check • ${MoneyCents.format(overchargeCents)} flagged")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "Follow up on $claimTitle before the 30-day billing dispute window closes. " +
                        "Detected discrepancy: ${MoneyCents.format(overchargeCents)}.",
                ),
            )
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .addAction(0, context.getString(R.string.notif_action_mark_disputed), markPending)
            .addAction(0, context.getString(R.string.notif_action_snooze_7d), snoozePending)
            .build()

        val hasPerm = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!hasPerm) return false

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        }.getOrDefault(false)
    }
}

class DisputeReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val claimId = inputData.getString(DisputeReminderScheduler.EXTRA_CLAIM_ID) ?: return Result.success()
        val dao = MediTallyDatabase.getInstance(applicationContext).mediTallyDao()
        val claim = dao.getClaimById(claimId)?.toDomain() ?: return Result.success()
        if (claim.disputeStatus == "DISPUTED_RESOLVED") return Result.success()
        val items = dao.getLineItemsForClaimOnce(claimId).map { it.toDomain() }
        val summary = ReconciliationAuditEngine.auditClaim(claim, items)
        DisputeReminderScheduler.showDisputeNotificationNow(
            context = applicationContext,
            claimId = claim.id,
            claimTitle = claim.title,
            overchargeCents = summary.detectedOverchargeCents,
        )
        return Result.success()
    }
}
