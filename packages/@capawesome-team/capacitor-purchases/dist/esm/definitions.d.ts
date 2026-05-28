export interface PurchasesPlugin {
    /**
     * Finish a transaction.
     *
     * Indicates to the App Store that the app delivered the purchased content
     * or enabled the service to finish the transaction.
     *
     * Only available on Android and iOS (15.0+).
     *
     * @since 0.1.0
     */
    finishTransaction(options: FinishTransactionOptions): Promise<void>;
    /**
     * Returns transaction details for all transactions made by the user
     * within your app.
     *
     * Only available on iOS (15.0+).
     *
     * @since 0.1.0
     */
    getAllTransactions(): Promise<GetAllTransactionsResult>;
    /**
     * Returns transaction details for currently owned items bought within your app.
     *
     * Only active subscriptions and non-consumed one-time purchases are returned.
     *
     * Only available on Android and iOS (15.0+).
     *
     * @since 0.1.0
     */
    getCurrentTransactions(): Promise<GetCurrentTransactionsResult>;
    /**
     * Get product details by product ID.
     *
     * Only available on Android and iOS (15.0+).
     *
     * @since 0.3.1
     */
    getProductById(options: GetProductByIdOptions): Promise<GetProductByIdResult>;
    /**
     * Get product details for multiple products by their IDs.
     *
     * Only available on Android and iOS (15.0+).
     *
     * @since 0.3.3
     */
    getProductsByIds(options: GetProductsByIdsOptions): Promise<GetProductsByIdsResult>;
    /**
     * Returns transaction details for all transactions that are not yet finished.
     *
     * Check for unfinished transactions at least once every app launch to ensure
     * that all transactions are processed correctly.
     *
     * Only available on Android and iOS (15.0+).
     *
     * @since 0.1.0
     */
    getUnfinishedTransactions(): Promise<GetUnfinishedTransactionsResult>;
    /**
     * Check if in-app purchases are supported on the device.
     *
     * @since 0.1.0
     */
    isAvailable(): Promise<IsAvailableResult>;
    /**
     * Check if an introductory offer is available for a product.
     *
     * On **iOS**, this uses StoreKit 2's `isEligibleForIntroOffer` to check if the customer
     * has already used an introductory offer for any subscription within the same subscription group.
     *
     * On **Android**, this checks if the product has any introductory pricing phases available.
     * Google Play automatically filters offers based on eligibility when querying products,
     * so if an intro offer is present, the user can purchase it.
     *
     * Only available on Android and iOS.
     *
     * @since 0.3.2
     */
    isIntroOfferAvailableForProduct(options: IsIntroOfferAvailableForProductOptions): Promise<IsIntroOfferAvailableForProductResult>;
    /**
     * Purchase a product by its ID.
     *
     * Make sure to call `finishTransaction(...)` after the purchase is complete
     * and the content has been delivered or the service has been enabled.
     *
     * Only available on Android and iOS (15.0+).
     *
     * @since 0.1.0
     */
    purchaseProduct(options: PurchaseProductOptions): Promise<PurchaseProductResult>;
    /**
     * Sync transactions with the App Store.
     *
     * This method is used to ensure that all transactions are up-to-date and
     * methods like `getCurrentTransactions` return the latest transactions.
     *
     * On **iOS**, calling this method will display a system dialog to the user
     * asking them to authenticate with their App Store credentials. Call this
     * method only in response to an explicit user action.
     *
     * On **Android**, this method silently queries and refreshes purchases from
     * Google Play without user interaction.
     *
     * Only available on Android and iOS (15.0+).
     *
     * @since 0.1.0
     */
    syncTransactions(): Promise<void>;
}
/**
 * @since 0.1.0
 */
export interface FinishTransactionOptions {
    /**
     * The ID of the transaction to finish.
     *
     * @since 0.1.0
     */
    transactionId: string;
}
/**
 * @since 0.1.0
 */
export interface GetAllTransactionsResult {
    /**
     * The transactions for the user.
     *
     * @since 0.1.0
     */
    transactions: Transaction[];
}
/**
 * @since 0.1.0
 */
export interface GetCurrentTransactionsResult {
    /**
     * The current transactions for the user.
     *
     * @since 0.1.0
     */
    transactions: Transaction[];
}
/**
 * @since 0.1.0
 */
export interface GetUnfinishedTransactionsResult {
    /**
     * The unfinished transactions for the user.
     *
     * @since 0.1.0
     */
    transactions: Transaction[];
}
/**
 * @since 0.1.0
 */
export interface IsAvailableResult {
    /**
     * Indicates whether in-app purchases are available on the device.
     *
     * @since 0.1.0
     */
    isAvailable: boolean;
}
/**
 * @since 0.1.0
 */
export interface PurchaseProductOptions {
    /**
     * The base plan ID of the subscription to purchase.
     *
     * Only available on Android.
     *
     * @since 0.3.5
     */
    basePlanId?: string;
    /**
     * The offer ID of the subscription offer to purchase.
     *
     * Only available on Android.
     *
     * @since 0.3.5
     */
    offerId?: string;
    /**
     * The billing plan type to purchase for a monthly-with-12-month-commitment
     * auto-renewable subscription.
     *
     * Only available on iOS (26.4+).
     *
     * @since 0.3.8
     */
    planType?: BillingPlanType;
    /**
     * The product ID of the product to purchase.
     *
     * On **Android**, this is the Product ID configured in Google Play Console.
     * On **iOS**, this is the Product ID configured in App Store Connect.
     *
     * @since 0.1.0
     */
    productId: string;
}
/**
 * @since 0.1.0
 */
export interface PurchaseProductResult {
    /**
     * The transaction that was created as a result of the purchase.
     *
     * @since 0.1.0
     */
    transaction?: Transaction;
}
/**
 * @since 0.1.0
 */
export interface Transaction {
    /**
     * The unique identifier for the transaction.
     *
     * @since 0.1.0
     */
    id: string;
    /**
     * The JWS (JSON Web Signature) representation of the transaction verification result.
     *
     * Pass this to your server to validate the purchase.
     *
     * If the transaction could not be verified, this will not be present.
     *
     * Only available on iOS.
     *
     * @since 0.1.0
     */
    verificationResult?: string;
    /**
     * A unique identifier that represents the user and the product ID
     * for the in-app product they purchased.
     *
     * Pass this to your server to validate the purchase.
     *
     * Only available on Android.
     *
     * @since 0.2.1
     */
    token?: string;
    /**
     * The product identifier associated with the transaction.
     *
     * @since 0.3.2
     */
    productId?: string;
    /**
     * The original JSON purchase data.
     *
     * Pass this to your server to validate the purchase.
     *
     * Only available on Android.
     *
     * @since 0.3.2
     */
    originalJson?: string;
    /**
     * The RSA signature for purchase verification.
     *
     * Pass this to your server to validate the purchase.
     *
     * Only available on Android.
     *
     * @since 0.3.2
     */
    signature?: string;
    /**
     * The billing plan type the user committed to when this transaction was made.
     *
     * Only available on iOS (26.4+).
     *
     * @since 0.3.8
     */
    planType?: BillingPlanType;
    /**
     * The commitment details for transactions made under a billing plan that
     * includes a commitment (e.g. monthly with 12-month commitment).
     *
     * Only available on iOS (26.4+).
     *
     * @since 0.3.8
     */
    commitmentInfo?: TransactionCommitmentInfo;
}
/**
 * The billing plan type for an auto-renewable subscription.
 *
 * @since 0.3.8
 */
export declare enum BillingPlanType {
    /**
     * The subscription is billed once per renewal period.
     *
     * @since 0.3.8
     */
    Monthly = "MONTHLY",
    /**
     * The subscription is paid in full upfront at the start of the commitment period.
     *
     * @since 0.3.8
     */
    UpFront = "UP_FRONT"
}
/**
 * The unit of time for a subscription period.
 *
 * @since 0.3.8
 */
export declare enum SubscriptionPeriodUnit {
    /**
     * @since 0.3.8
     */
    Day = "DAY",
    /**
     * @since 0.3.8
     */
    Week = "WEEK",
    /**
     * @since 0.3.8
     */
    Month = "MONTH",
    /**
     * @since 0.3.8
     */
    Year = "YEAR",
    /**
     * The unit of time is not recognized by this plugin version.
     *
     * @since 0.3.8
     */
    Unknown = "UNKNOWN"
}
/**
 * A length of time for a subscription period.
 *
 * @since 0.3.8
 */
export interface SubscriptionPeriod {
    /**
     * The number of units in the period.
     *
     * @since 0.3.8
     * @example 1
     */
    value: number;
    /**
     * The unit of time for the period.
     *
     * @since 0.3.8
     */
    unit: SubscriptionPeriodUnit;
}
/**
 * The pricing terms for a billing plan of an auto-renewable subscription.
 *
 * @since 0.3.8
 */
export interface PricingTerms {
    /**
     * The plan type the pricing terms apply to.
     *
     * @since 0.3.8
     */
    planType: BillingPlanType;
    /**
     * The price billed per billing period, as a decimal number.
     *
     * @since 0.3.8
     * @example 9.99
     */
    price: number;
    /**
     * The localized price string billed per billing period, formatted for display.
     *
     * @since 0.3.8
     * @example '$9.99'
     */
    displayPrice: string;
    /**
     * The duration of one billing period.
     *
     * @since 0.3.8
     */
    period: SubscriptionPeriod;
    /**
     * The total commitment details that apply to this billing plan.
     *
     * @since 0.3.8
     */
    commitmentInfo: PricingTermsCommitmentInfo;
}
/**
 * The total commitment details of a billing plan.
 *
 * @since 0.3.8
 */
export interface PricingTermsCommitmentInfo {
    /**
     * The total committed price, as a decimal number.
     *
     * @since 0.3.8
     * @example 119.88
     */
    price: number;
    /**
     * The localized total committed price string, formatted for display.
     *
     * @since 0.3.8
     * @example '$119.88'
     */
    displayPrice: string;
    /**
     * The total commitment duration.
     *
     * @since 0.3.8
     */
    period: SubscriptionPeriod;
}
/**
 * The commitment details for a transaction.
 *
 * @since 0.3.8
 */
export interface TransactionCommitmentInfo {
    /**
     * The 1-based number of the current billing period within the commitment.
     *
     * @since 0.3.8
     * @example 3
     */
    billingPeriodNumber: number;
    /**
     * The total number of billing periods in the commitment.
     *
     * @since 0.3.8
     * @example 12
     */
    totalBillingPeriods: number;
    /**
     * The date the commitment expires, as an ISO 8601 string.
     *
     * @since 0.3.8
     * @example '2027-05-13T00:00:00.000Z'
     */
    expirationDate: string;
    /**
     * The price charged for this billing period, as a decimal number.
     *
     * @since 0.3.8
     * @example 9.99
     */
    price: number;
}
/**
 * @since 0.1.0
 */
export declare enum ErrorCode {
    /**
     * The provided `planType` is not a supported billing plan type.
     *
     * @since 0.3.8
     */
    InvalidPlanType = "INVALID_PLAN_TYPE",
    /**
     * The operation is pending, and requires action from the user.
     *
     * @since 0.1.0
     */
    Pending = "PENDING",
    /**
     * The device does not support biometric authentication.
     *
     * @since 0.1.0
     */
    Unavailable = "UNAVAILABLE",
    /**
     * The user canceled the operation.
     *
     * @since 0.1.0
     */
    UserCanceled = "USER_CANCELED"
}
/**
 * @since 0.3.1
 */
export declare enum ProductType {
    /**
     * A consumable in-app product.
     *
     * On Android, this is ProductType.INAPP.
     * On iOS, this is Product.ProductType.consumable.
     *
     * @since 0.3.1
     */
    Consumable = "CONSUMABLE",
    /**
     * A non-consumable in-app product.
     *
     * On iOS, this is Product.ProductType.nonConsumable.
     *
     * Only available on iOS.
     *
     * @since 0.3.1
     */
    NonConsumable = "NON_CONSUMABLE",
    /**
     * An auto-renewable subscription.
     *
     * On Android, this is ProductType.SUBS.
     * On iOS, this is Product.ProductType.autoRenewable.
     *
     * @since 0.3.1
     */
    AutoRenewableSubscription = "AUTO_RENEWABLE_SUBSCRIPTION",
    /**
     * A non-renewing subscription.
     *
     * On iOS, this is Product.ProductType.nonRenewable.
     *
     * Only available on iOS.
     *
     * @since 0.3.1
     */
    NonRenewableSubscription = "NON_RENEWABLE_SUBSCRIPTION"
}
/**
 * @since 0.3.3
 */
export declare enum ProductCategory {
    /**
     * In-app products (consumables and non-consumables).
     *
     * On Android, this maps to `BillingClient.ProductType.INAPP`.
     *
     * @since 0.3.3
     */
    InApp = "IN_APP",
    /**
     * Subscription products.
     *
     * On Android, this maps to `BillingClient.ProductType.SUBS`.
     *
     * @since 0.3.3
     */
    Subscription = "SUBSCRIPTION"
}
/**
 * Represents an in-app product available for purchase.
 *
 * @since 0.3.1
 */
export interface Product {
    /**
     * The unique product identifier.
     *
     * @since 0.3.1
     * @example 'com.example.product.coins_100'
     */
    id: string;
    /**
     * The localized display name of the product.
     *
     * On Android, this uses ProductDetails.getName().
     * On iOS, this uses Product.displayName.
     *
     * @since 0.3.1
     * @example '100 Gold Coins'
     */
    displayName: string;
    /**
     * The localized description of the product.
     *
     * @since 0.3.1
     * @example 'Get 100 gold coins to use in the game'
     */
    description: string;
    /**
     * The localized price string, formatted for display.
     *
     * @since 0.3.1
     * @example '$9.99'
     */
    displayPrice: string;
    /**
     * The price as a decimal number.
     *
     * On Android, this is calculated from priceAmountMicros / 1,000,000.
     * On iOS, this uses Product.price as a decimal.
     *
     * @since 0.3.1
     * @example 9.99
     */
    price: number;
    /**
     * The ISO 4217 currency code.
     *
     * On Android, this uses priceCurrencyCode.
     * On iOS, this uses priceFormatStyle.currencyCode.
     *
     * @since 0.3.1
     * @example 'USD'
     */
    currencyCode: string;
    /**
     * The type of product.
     *
     * @since 0.3.1
     */
    type: ProductType;
    /**
     * The pricing terms available for the product, one entry per billing plan.
     *
     * Only present for auto-renewable subscriptions that are configured with
     * multiple billing plans (e.g. monthly with 12-month commitment).
     *
     * Only available on iOS (26.4+).
     *
     * @since 0.3.8
     */
    pricingTerms?: PricingTerms[];
}
/**
 * @since 0.3.1
 */
export interface GetProductByIdOptions {
    /**
     * The category of product to fetch.
     *
     * If not specified, the plugin will query both categories.
     *
     * Only available on Android.
     *
     * @since 0.3.3
     */
    productCategory?: ProductCategory;
    /**
     * The product ID of the product to retrieve.
     *
     * On Android, this is the Product ID configured in Google Play Console.
     * On iOS, this is the Product ID configured in App Store Connect.
     *
     * @since 0.3.1
     * @example 'com.example.product.coins_100'
     */
    productId: string;
}
/**
 * @since 0.3.1
 */
export interface GetProductByIdResult {
    /**
     * The product details.
     *
     * @since 0.3.1
     */
    product: Product;
}
/**
 * @since 0.3.3
 */
export interface GetProductsByIdsOptions {
    /**
     * The category of products to fetch.
     *
     * If not specified, the plugin will query both categories.
     *
     * Only available on Android.
     *
     * @since 0.3.3
     */
    productCategory?: ProductCategory;
    /**
     * The product IDs of the products to retrieve.
     *
     * On Android, these are the Product IDs configured in Google Play Console.
     * On iOS, these are the Product IDs configured in App Store Connect.
     *
     * @since 0.3.3
     * @example ['com.example.product.coins_100', 'com.example.product.coins_500']
     */
    productIds: string[];
}
/**
 * @since 0.3.3
 */
export interface GetProductsByIdsResult {
    /**
     * The product details for the requested products.
     *
     * Note: If some products are not found, they will not be included in the array.
     * The array may contain fewer products than requested.
     *
     * @since 0.3.3
     */
    products: Product[];
}
/**
 * @since 0.3.2
 */
export interface IsIntroOfferAvailableForProductOptions {
    /**
     * The product ID of the subscription to check.
     *
     * @since 0.3.2
     */
    productId: string;
}
/**
 * @since 0.3.2
 */
export interface IsIntroOfferAvailableForProductResult {
    /**
     * Whether an introductory offer is available for the product.
     *
     * @since 0.3.2
     */
    isIntroOfferAvailable: boolean;
}
