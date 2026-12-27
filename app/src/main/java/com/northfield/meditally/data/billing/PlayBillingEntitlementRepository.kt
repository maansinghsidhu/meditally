package com.northfield.meditally.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.meditally.BuildConfig
import com.northfield.meditally.data.prefs.AppPreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Google Play Billing Library v8.0.0 entitlement manager.
 * Handles ON_RESUME reconciliation, pending purchases safely (never granting Pro prematurely),
 * purchase acknowledgment, Restore Purchases, and DataStore-backed offline Pro preview mode.
 */
class PlayBillingEntitlementRepository(
    context: Context,
    private val preferencesStore: AppPreferencesStore,
) : EntitlementRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(EntitlementState())
    override val state: StateFlow<EntitlementState> = _state.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    @Volatile
    private var cachedPlayPro = false

    @Volatile
    private var cachedPreviewPro = false

    @Volatile
    private var hasPending = false

    private val previewExplicitlyToggled = AtomicBoolean(false)

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    processPurchaseList(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusBannerMessage = "Purchase canceled.") }
            }
            else -> {
                _state.update {
                    it.copy(statusBannerMessage = "Play Billing unavailable (${result.debugMessage}).")
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .enableAutoServiceReconnection()
        .build()

    init {
        scope.launch {
            preferencesStore.preferencesFlow.collect { prefs ->
                if (!previewExplicitlyToggled.get()) {
                    cachedPreviewPro = prefs.proPreviewEnabled
                }
                if (!cachedPlayPro && prefs.playEntitlementCachedPro) {
                    cachedPlayPro = true
                }
                publishStatus()
            }
        }
        connectAndQuery()
    }

    private fun connectAndQuery() {
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isPlayConnected = true) }
                            queryCatalog()
                            queryExistingPurchases()
                        } else {
                            _state.update { it.copy(isPlayConnected = false) }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isPlayConnected = false) }
                    }
                },
            )
        }
    }

    override fun refreshPurchases() {
        if (billingClient.isReady) {
            queryExistingPurchases()
        } else {
            connectAndQuery()
        }
    }

    override fun restorePurchases() {
        if (!billingClient.isReady) {
            _state.update {
                it.copy(statusBannerMessage = "Connecting to Google Play to check purchases...")
            }
            connectAndQuery()
            return
        }
        queryExistingPurchases(userRequestedRestore = true)
    }

    override suspend fun setProPreviewEnabled(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        previewExplicitlyToggled.set(true)
        cachedPreviewPro = enabled
        publishStatus(
            banner = if (enabled) {
                "Debug/QA Pro Preview active — all Pro AI & PDF tools unlocked for offline testing."
            } else {
                "Returned to standard entitlement mode."
            },
        )
        preferencesStore.setProPreviewEnabled(enabled)
    }

    override fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsMap[productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusBannerMessage = "Google Play catalog unavailable in this build. " +
                        "Use Debug Pro Preview below for offline verification.",
                )
            }
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    private fun queryCatalog() {
        queryProductGroup(
            ids = listOf(MediTallyProducts.MONTHLY_SUB_ID, MediTallyProducts.YEARLY_SUB_ID),
            productType = BillingClient.ProductType.SUBS,
        )
        queryProductGroup(
            ids = listOf(MediTallyProducts.LIFETIME_INAPP_ID),
            productType = BillingClient.ProductType.INAPP,
        )
    }

    private fun queryProductGroup(ids: List<String>, productType: String) {
        val products = ids.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()
        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                result.productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
                refreshOfferCards()
            }
        }
    }

    private fun queryExistingPurchases(userRequestedRestore: Boolean = false) {
        val activePurchases = mutableListOf<Purchase>()
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsList ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                activePurchases.addAll(subsList)
            }
            val inappParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
            billingClient.queryPurchasesAsync(inappParams) { inappResult, inappList ->
                if (inappResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    activePurchases.addAll(inappList)
                }
                processPurchaseList(activePurchases, userRequestedRestore)
            }
        }
    }

    internal fun processPurchaseList(
        purchases: List<Purchase>,
        userRequestedRestore: Boolean = false,
    ) {
        val validIds = setOf(
            MediTallyProducts.MONTHLY_SUB_ID,
            MediTallyProducts.YEARLY_SUB_ID,
            MediTallyProducts.LIFETIME_INAPP_ID,
        )
        var verifiedPro = false
        var pendingFound = false

        for (purchase in purchases) {
            if (purchase.products.none { it in validIds }) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    verifiedPro = true
                    if (!purchase.isAcknowledged) {
                        acknowledge(purchase)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pendingFound = true
                }
            }
        }

        cachedPlayPro = verifiedPro
        hasPending = pendingFound
        scope.launch {
            preferencesStore.setPlayEntitlementCachedPro(verifiedPro)
        }
        val banner = when {
            userRequestedRestore && verifiedPro -> "Pro entitlement restored from Google Play."
            userRequestedRestore && pendingFound -> "Payment is still pending confirmation from Google Play."
            userRequestedRestore -> "No prior MediTally Pro purchases found for this Play account."
            pendingFound -> "Pending payment detected — Pro features unlock once Google Play confirms."
            else -> null
        }
        publishStatus(banner)
    }

    private fun acknowledge(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { /* Handled asynchronously */ }
    }

    private fun refreshOfferCards() {
        val defaults = EntitlementState.defaultFallbackOffers()
        val updated = defaults.map { base ->
            val details = productDetailsMap[base.productId] ?: return@map base
            val livePrice = if (base.isSubscription) {
                details.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
            } else {
                details.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (livePrice.isNullOrBlank()) {
                base
            } else {
                base.copy(formattedPrice = livePrice, isAvailableFromPlay = true)
            }
        }
        _state.update { it.copy(offers = updated) }
    }

    private fun publishStatus(banner: String? = _state.value.statusBannerMessage) {
        val nextStatus = when {
            cachedPlayPro -> EntitlementStatus.PRO_ACTIVE
            cachedPreviewPro -> EntitlementStatus.PRO_PREVIEW
            hasPending -> EntitlementStatus.PENDING_CONFIRMATION
            else -> EntitlementStatus.FREE
        }
        val label = when (nextStatus) {
            EntitlementStatus.PRO_ACTIVE -> "MediTally Pro (Google Play)"
            EntitlementStatus.PRO_PREVIEW -> "MediTally Pro (QA Preview)"
            EntitlementStatus.PENDING_CONFIRMATION -> "Purchase Pending Confirmation"
            EntitlementStatus.FREE -> "Free Offline Tier"
        }
        _state.update {
            it.copy(
                status = nextStatus,
                activePlanLabel = label,
                isPreviewEnabled = cachedPreviewPro,
                hasPendingPurchase = hasPending,
                statusBannerMessage = banner,
            )
        }
    }
}
