package lk.dinadasuna.calendar.billing

import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.PurchasesUpdatedListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SubscriptionTier {
    FREE,
    PREMIUM
}

enum class PremiumProductId(val sku: String) {
    MONTHLY("dinadasuna_premium_monthly"),
    YEARLY("dinadasuna_premium_yearly"),
    LIFETIME("dinadasuna_premium_lifetime")
}

data class BillingState(
    val currentTier: SubscriptionTier = SubscriptionTier.FREE,
    val isBillingArchitectureReady: Boolean = true,
    val isLiveBillingActivated: Boolean = false,
    val adsEnabled: Boolean = false,
    val configuredProductIds: List<String> = PremiumProductId.entries.map { it.sku }
)

/**
 * Google Play Billing architecture boundary for Dinadasuna V1.0.
 *
 * Design rules strictly enforced:
 * - Prepares clean BillingClient construction and product SKU catalog for future subscriptions
 *   or lifetime unlock.
 * - Does NOT activate real payments, initiate live billing flows, or simulate fake purchases.
 * - Does NOT enable advertisements without explicit approval.
 */
class PlayBillingArchitectureManager(private val context: Context) {

    private val _billingState = MutableStateFlow(BillingState())
    val billingState: StateFlow<BillingState> = _billingState.asStateFlow()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { _, _ ->
        // Reserved for future live Google Play Billing activation once approved.
    }

    /**
     * Builds a lazily initialized BillingClient instance ready for Play Console activation
     * when the publisher explicitly enables live billing in a future release.
     */
    fun createPreparedBillingClient(): BillingClient {
        return BillingClient.newBuilder(context.applicationContext)
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases(
                com.android.billingclient.api.PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .build()
    }
}
