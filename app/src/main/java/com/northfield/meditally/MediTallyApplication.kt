package com.northfield.meditally

import android.app.Application
import com.northfield.meditally.notifications.DisputeReminderScheduler

class MediTallyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DisputeReminderScheduler.ensureChannel(this)
    }
}
