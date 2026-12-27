package com.northfield.meditally.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.meditally.MainActivity
import com.northfield.meditally.data.db.MediTallyDatabase
import com.northfield.meditally.domain.MoneyCents
import com.northfield.meditally.domain.ReconciliationAuditEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Jetpack Glance Home Screen Widget displaying active claim discrepancy & 1-tap launch into Audit Deck. */
class MediTallyGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            runCatching {
                val dao = MediTallyDatabase.getInstance(context).mediTallyDao()
                val claims = dao.getAllClaimsOnce().map { it.toDomain() }
                val first = claims.firstOrNull()
                if (first == null) {
                    WidgetSnapshot("No Active Claim", "$0.00", "Tap to audit an EOB or bill")
                } else {
                    val items = dao.getLineItemsForClaimOnce(first.id).map { it.toDomain() }
                    val summary = ReconciliationAuditEngine.auditClaim(first, items)
                    val expectedText = MoneyCents.format(summary.totalExpectedPatientCents)
                    WidgetSnapshot(
                        claimTitle = first.title,
                        overchargeFormatted = MoneyCents.format(summary.detectedOverchargeCents),
                        subtitle = "${summary.findings.size} alerts • Expected $expectedText",
                    )
                }
            }.getOrElse {
                WidgetSnapshot("MediTally Ledger", "$0.00", "Tap to open offline audit")
            }
        }

        provideContent {
            WidgetContent(snapshot)
        }
    }

    @Composable
    private fun WidgetContent(snapshot: WidgetSnapshot) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFFF4F9F9))
                .padding(14.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = "MEDITALLY AUDIT",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF0F766E)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = snapshot.claimTitle,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF0F1B1D)),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = "${snapshot.overchargeFormatted} flagged",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFC2410C)),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = snapshot.subtitle,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF384D50)),
                    fontSize = 12.sp,
                ),
                maxLines = 1,
            )
        }
    }

    private data class WidgetSnapshot(
        val claimTitle: String,
        val overchargeFormatted: String,
        val subtitle: String,
    )
}

class MediTallyGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MediTallyGlanceWidget()
}
