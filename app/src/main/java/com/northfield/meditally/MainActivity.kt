package com.northfield.meditally

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.meditally.notifications.DisputeReminderScheduler
import com.northfield.meditally.ui.MediTallyApp
import com.northfield.meditally.ui.MediTallyViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MediTallyViewModel by viewModels {
        MediTallyViewModel.Factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)
        setContent {
            MediTallyApp(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshBilling()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val claimFromNotification = intent.getStringExtra(DisputeReminderScheduler.EXTRA_CLAIM_ID)
        if (!claimFromNotification.isNullOrBlank()) {
            viewModel.selectClaim(claimFromNotification)
        }

        val sharedUri: Uri? = when (intent.action) {
            Intent.ACTION_SEND -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
            }
            Intent.ACTION_VIEW -> intent.data
            else -> null
        }

        if (sharedUri != null) {
            viewModel.ingestPortalUri(sharedUri, openScannerOnDone = true)
        }
    }
}
