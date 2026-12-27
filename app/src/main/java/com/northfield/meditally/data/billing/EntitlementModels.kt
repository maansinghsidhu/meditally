package com.northfield.meditally.data.billing

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

/** Product identifiers matching Google Play Console monetized SKUs. */
object MediTallyProducts {
    const val MONTHLY_SUB_ID = "meditally_pro_monthly"
    const val YEARLY_SUB_ID = "meditally_pro_yearly"
    const val LIFETIME_INAPP_ID = "meditally_pro_lifetime"
}

/** High-level purchase & entitlement state exposed to the Compose UI. */
enum class EntitlementStatus {
    FREE,
    PENDING_CONFIRMATION,
    PRO_ACTIVE,
    PRO_PREVIEW,
}

data class ProOfferUi(
    val productId: String,
    val title: String,
    val formattedPrice: String,
    val billingPeriodLabel: String,
    val isBestValue: Boolean,
    val isSubscription: Boolean,
    val isAvailableFromPlay: Boolean,
)

data class EntitlementState(
    val status: EntitlementStatus = EntitlementStatus.FREE,
    val activePlanLabel: String = "Free Offline Tier",
    val isPlayConnected: Boolean = false,
    val isPreviewEnabled: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val statusBannerMessage: String? = null,
    val offers: List<ProOfferUi> = defaultFallbackOffers(),
) {
    val isProUnlocked: Boolean
        get() = status == EntitlementStatus.PRO_ACTIVE || status == EntitlementStatus.PRO_PREVIEW

    companion object {
        fun defaultFallbackOffers(): List<ProOfferUi> = listOf(
            ProOfferUi(
                productId = MediTallyProducts.YEARLY_SUB_ID,
                title = "MediTally Pro Annual",
                formattedPrice = "$34.99",
                billingPeriodLabel = "/ year",
                isBestValue = true,
                isSubscription = true,
                isAvailableFromPlay = false,
            ),
            ProOfferUi(
                productId = MediTallyProducts.MONTHLY_SUB_ID,
                title = "MediTally Pro Monthly",
                formattedPrice = "$5.99",
                billingPeriodLabel = "/ month",
                isBestValue = false,
                isSubscription = true,
                isAvailableFromPlay = false,
            ),
            ProOfferUi(
                productId = MediTallyProducts.LIFETIME_INAPP_ID,
                title = "MediTally Pro Lifetime",
                formattedPrice = "$59.99",
                billingPeriodLabel = "one-time",
                isBestValue = false,
                isSubscription = false,
                isAvailableFromPlay = false,
            ),
        )
    }
}

/** Repository contract for Play Billing v8 entitlements and offline QA preview control. */
interface EntitlementRepository {
    val state: StateFlow<EntitlementState>

    fun refreshPurchases()

    fun launchPurchase(activity: Activity, productId: String)

    fun restorePurchases()

    suspend fun setProPreviewEnabled(enabled: Boolean)
}
