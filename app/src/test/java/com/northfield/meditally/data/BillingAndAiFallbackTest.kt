package com.northfield.meditally.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.meditally.data.ai.AiBillExtractorRepository
import com.northfield.meditally.data.ai.AiSourceMode
import com.northfield.meditally.data.billing.EntitlementStatus
import com.northfield.meditally.data.billing.PlayBillingEntitlementRepository
import com.northfield.meditally.data.db.SeedClaimsFactory
import com.northfield.meditally.data.prefs.AppPreferencesStore
import com.northfield.meditally.domain.ReconciliationAuditEngine
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BillingAndAiFallbackTest {

    @Test
    fun `ai extractor falls back deterministically when google-services is absent in CI`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = AiBillExtractorRepository(context)
        val (claims, items) = SeedClaimsFactory.createSeedClaims()
        val erClaim = claims.first().toDomain()
        val erItems = items.map { it.toDomain() }.filter { it.claimId == erClaim.id }
        val summary = ReconciliationAuditEngine.auditClaim(erClaim, erItems)

        val result = repo.analyzeClaimWithAi(erClaim, erItems, summary)
        assertEquals(AiSourceMode.OFFLINE_ENGINE_PREVIEW, result.sourceMode)
        assertTrue(result.disputeLetterDraft.contains("No Surprises Act"))
        assertTrue(result.upcodingAlerts.isNotEmpty())
        assertEquals(erItems.size, result.lineExplanations.size)
    }

    @Test
    fun `entitlement starts free and honors QA pro preview toggle`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = AppPreferencesStore(context)
        val repo = PlayBillingEntitlementRepository(context, prefs)

        assertFalse(repo.state.value.isProUnlocked)
        assertEquals(EntitlementStatus.FREE, repo.state.value.status)

        repo.setProPreviewEnabled(true)
        assertTrue(repo.state.value.isProUnlocked)
        assertEquals(EntitlementStatus.PRO_PREVIEW, repo.state.value.status)

        repo.setProPreviewEnabled(false)
        assertFalse(repo.state.value.isProUnlocked)
    }
}
