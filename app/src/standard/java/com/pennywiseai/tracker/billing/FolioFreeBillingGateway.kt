// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.billing

import android.app.Activity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Folio's Play build: every feature is free, so everyone is "Pro", there is nothing to sell
 * and no purchase flow. Same behaviour as [the F-Droid stub][PurchaseGateway]; upstream's
 * [PlayBillingGateway] stays in the source, unbound, so nothing links to the original
 * developer's products.
 */
@Singleton
class FolioFreeBillingGateway @Inject constructor() : PurchaseGateway {

    override val isPro: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()
    override val isInitialized: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()

    override val products: StateFlow<List<ProProduct>> =
        MutableStateFlow(emptyList<ProProduct>()).asStateFlow()

    override suspend fun refresh(): PurchaseResult = PurchaseResult.Unsupported

    override suspend fun launchPurchase(
        activity: Activity,
        product: ProProduct,
    ): PurchaseResult = PurchaseResult.Unsupported
}
