package com.northfield.meditally.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.northfield.meditally.data.db.MediTallyDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Handles inline rich-notification actions (`Mark Disputed` and `Snooze 7 Days`) offline in Room. */
class DisputeNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val claimId = intent.getStringExtra(DisputeReminderScheduler.EXTRA_CLAIM_ID) ?: return
        val notifId = intent.getIntExtra(DisputeReminderScheduler.EXTRA_NOTIFICATION_ID, -1)
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = MediTallyDatabase.getInstance(context).mediTallyDao()
                when (intent.action) {
                    DisputeReminderScheduler.ACTION_MARK_DISPUTED -> {
                        dao.updateClaimDisputeState(
                            claimId = claimId,
                            status = "DISPUTED_RESOLVED",
                            dueEpochDay = null,
                            nowMillis = System.currentTimeMillis(),
                        )
                    }
                    DisputeReminderScheduler.ACTION_SNOOZE_7D -> {
                        val nextDue = LocalDate.now().plusDays(7).toEpochDay()
                        dao.updateClaimDisputeState(
                            claimId = claimId,
                            status = "SNOOZED_7D",
                            dueEpochDay = nextDue,
                            nowMillis = System.currentTimeMillis(),
                        )
                        DisputeReminderScheduler.scheduleFollowUpWindow(context, claimId, delayDays = 7L)
                    }
                }
                if (notifId > 0) {
                    runCatching { NotificationManagerCompat.from(context).cancel(notifId) }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
