package com.pennywiseai.tracker.di

import com.pennywiseai.tracker.billing.EntitlementSource
import com.pennywiseai.tracker.billing.FolioFreeBillingGateway
import com.pennywiseai.tracker.billing.PurchaseGateway
import com.pennywiseai.tracker.billing.PurchaseLauncher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt bindings for the standard (Play Store) flavor. [PurchaseGateway] is
 * implemented by Google Play Billing 9; the narrow interfaces ([EntitlementSource]
 * for readers, [PurchaseLauncher] for the paywall) bind to the same singleton
 * so consumers can depend on only what they need (ISP).
 *
 * F-Droid has a sibling module under `app/src/fdroid/` binding everything to
 * the always-Pro stub. Shared `main` sources only ever import the interfaces.
 *
 * Folio: everything is free, so the Play build binds [FolioFreeBillingGateway] too;
 * upstream's PlayBillingGateway is kept in the source but unbound.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class BillingModule {

    @Binds
    @Singleton
    abstract fun bindPurchaseGateway(impl: FolioFreeBillingGateway): PurchaseGateway

    @Binds
    @Singleton
    abstract fun bindEntitlementSource(impl: FolioFreeBillingGateway): EntitlementSource

    @Binds
    @Singleton
    abstract fun bindPurchaseLauncher(impl: FolioFreeBillingGateway): PurchaseLauncher
}
