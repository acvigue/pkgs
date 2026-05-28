/**
 * The billing plan type for an auto-renewable subscription.
 *
 * @since 0.3.8
 */
export var BillingPlanType;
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
})(BillingPlanType || (BillingPlanType = {}));
/**
 * The unit of time for a subscription period.
 *
 * @since 0.3.8
 */
export var SubscriptionPeriodUnit;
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
})(SubscriptionPeriodUnit || (SubscriptionPeriodUnit = {}));
/**
 * @since 0.1.0
 */
export var ErrorCode;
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
})(ErrorCode || (ErrorCode = {}));
/**
 * @since 0.3.1
 */
export var ProductType;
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
})(ProductType || (ProductType = {}));
/**
 * @since 0.3.3
 */
export var ProductCategory;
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
})(ProductCategory || (ProductCategory = {}));
//# sourceMappingURL=definitions.js.map