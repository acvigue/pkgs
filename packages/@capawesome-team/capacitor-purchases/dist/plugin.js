var capacitorPurchases = (function (exports, core) {
    'use strict';

    /**
     * The billing plan type for an auto-renewable subscription.
     *
     * @since 0.3.8
     */
    exports.BillingPlanType = void 0;
    (function (BillingPlanType) {
        /**
         * The subscription is billed once per renewal period.
         *
         * @since 0.3.8
         */
        BillingPlanType["Monthly"] = "MONTHLY";
        /**
         * The subscription is paid in full upfront at the start of the commitment period.
         *
         * @since 0.3.8
         */
        BillingPlanType["UpFront"] = "UP_FRONT";
    })(exports.BillingPlanType || (exports.BillingPlanType = {}));
    /**
     * The unit of time for a subscription period.
     *
     * @since 0.3.8
     */
    exports.SubscriptionPeriodUnit = void 0;
    (function (SubscriptionPeriodUnit) {
        /**
         * @since 0.3.8
         */
        SubscriptionPeriodUnit["Day"] = "DAY";
        /**
         * @since 0.3.8
         */
        SubscriptionPeriodUnit["Week"] = "WEEK";
        /**
         * @since 0.3.8
         */
        SubscriptionPeriodUnit["Month"] = "MONTH";
        /**
         * @since 0.3.8
         */
        SubscriptionPeriodUnit["Year"] = "YEAR";
        /**
         * The unit of time is not recognized by this plugin version.
         *
         * @since 0.3.8
         */
        SubscriptionPeriodUnit["Unknown"] = "UNKNOWN";
    })(exports.SubscriptionPeriodUnit || (exports.SubscriptionPeriodUnit = {}));
    /**
     * @since 0.1.0
     */
    exports.ErrorCode = void 0;
    (function (ErrorCode) {
        /**
         * The provided `planType` is not a supported billing plan type.
         *
         * @since 0.3.8
         */
        ErrorCode["InvalidPlanType"] = "INVALID_PLAN_TYPE";
        /**
         * The operation is pending, and requires action from the user.
         *
         * @since 0.1.0
         */
        ErrorCode["Pending"] = "PENDING";
        /**
         * The device does not support biometric authentication.
         *
         * @since 0.1.0
         */
        ErrorCode["Unavailable"] = "UNAVAILABLE";
        /**
         * The user canceled the operation.
         *
         * @since 0.1.0
         */
        ErrorCode["UserCanceled"] = "USER_CANCELED";
    })(exports.ErrorCode || (exports.ErrorCode = {}));
    /**
     * @since 0.3.1
     */
    exports.ProductType = void 0;
    (function (ProductType) {
        /**
         * A consumable in-app product.
         *
         * On Android, this is ProductType.INAPP.
         * On iOS, this is Product.ProductType.consumable.
         *
         * @since 0.3.1
         */
        ProductType["Consumable"] = "CONSUMABLE";
        /**
         * A non-consumable in-app product.
         *
         * On iOS, this is Product.ProductType.nonConsumable.
         *
         * Only available on iOS.
         *
         * @since 0.3.1
         */
        ProductType["NonConsumable"] = "NON_CONSUMABLE";
        /**
         * An auto-renewable subscription.
         *
         * On Android, this is ProductType.SUBS.
         * On iOS, this is Product.ProductType.autoRenewable.
         *
         * @since 0.3.1
         */
        ProductType["AutoRenewableSubscription"] = "AUTO_RENEWABLE_SUBSCRIPTION";
        /**
         * A non-renewing subscription.
         *
         * On iOS, this is Product.ProductType.nonRenewable.
         *
         * Only available on iOS.
         *
         * @since 0.3.1
         */
        ProductType["NonRenewableSubscription"] = "NON_RENEWABLE_SUBSCRIPTION";
    })(exports.ProductType || (exports.ProductType = {}));
    /**
     * @since 0.3.3
     */
    exports.ProductCategory = void 0;
    (function (ProductCategory) {
        /**
         * In-app products (consumables and non-consumables).
         *
         * On Android, this maps to `BillingClient.ProductType.INAPP`.
         *
         * @since 0.3.3
         */
        ProductCategory["InApp"] = "IN_APP";
        /**
         * Subscription products.
         *
         * On Android, this maps to `BillingClient.ProductType.SUBS`.
         *
         * @since 0.3.3
         */
        ProductCategory["Subscription"] = "SUBSCRIPTION";
    })(exports.ProductCategory || (exports.ProductCategory = {}));

    const Purchases = core.registerPlugin('Purchases', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.PurchasesWeb()),
    });

    class PurchasesWeb extends core.WebPlugin {
        async finishTransaction(_options) {
            throw this.createUnimplementedError();
        }
        async getAllTransactions() {
            throw this.createUnimplementedError();
        }
        async getCurrentTransactions() {
            throw this.createUnimplementedError();
        }
        async getProductById(_options) {
            throw this.createUnimplementedError();
        }
        async getProductsByIds(_options) {
            throw this.createUnimplementedError();
        }
        async getUnfinishedTransactions() {
            throw this.createUnimplementedError();
        }
        async isAvailable() {
            return {
                isAvailable: false,
            };
        }
        async isIntroOfferAvailableForProduct(_options) {
            throw this.createUnimplementedError();
        }
        async purchaseProduct(_options) {
            throw this.createUnimplementedError();
        }
        async syncTransactions() {
            throw this.createUnimplementedError();
        }
        createUnimplementedError() {
            return new core.CapacitorException('This plugin method is not implemented on this platform.', core.ExceptionCode.Unimplemented);
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        PurchasesWeb: PurchasesWeb
    });

    exports.Purchases = Purchases;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
