/**
 * Network environment for Superwall API requests.
 *
 * @since 0.0.1
 */
export var NetworkEnvironment;
(function (NetworkEnvironment) {
    /**
     * Production environment.
     *
     * @since 0.0.1
     */
    NetworkEnvironment["Release"] = "RELEASE";
    /**
     * Development environment for testing.
     *
     * @since 0.0.1
     */
    NetworkEnvironment["Developer"] = "DEVELOPER";
})(NetworkEnvironment || (NetworkEnvironment = {}));
/**
 * Log level for SDK logging.
 *
 * @since 0.0.1
 */
export var LogLevel;
(function (LogLevel) {
    /**
     * Debug level logging.
     *
     * @since 0.0.1
     */
    LogLevel["Debug"] = "DEBUG";
    /**
     * Info level logging.
     *
     * @since 0.0.1
     */
    LogLevel["Info"] = "INFO";
    /**
     * Warning level logging.
     *
     * @since 0.0.1
     */
    LogLevel["Warn"] = "WARN";
    /**
     * Error level logging.
     *
     * @since 0.0.1
     */
    LogLevel["Error"] = "ERROR";
})(LogLevel || (LogLevel = {}));
/**
 * Log scope for SDK logging.
 *
 * @since 0.0.1
 */
export var LogScope;
(function (LogScope) {
    /**
     * All log scopes.
     *
     * @since 0.0.1
     */
    LogScope["All"] = "ALL";
    /**
     * Analytics related logs.
     *
     * @since 0.0.1
     */
    LogScope["Analytics"] = "ANALYTICS";
    /**
     * Configuration related logs.
     *
     * @since 0.0.1
     */
    LogScope["Config"] = "CONFIG";
    /**
     * Event tracking logs.
     *
     * @since 0.0.1
     */
    LogScope["Events"] = "EVENTS";
    /**
     * Paywall related logs.
     *
     * @since 0.0.1
     */
    LogScope["Paywalls"] = "PAYWALLS";
    /**
     * Purchase related logs.
     *
     * @since 0.0.1
     */
    LogScope["Purchases"] = "PURCHASES";
})(LogScope || (LogScope = {}));
/**
 * Subscription status.
 *
 * @since 0.0.1
 */
export var SubscriptionStatus;
(function (SubscriptionStatus) {
    /**
     * Subscription status is unknown.
     *
     * @since 0.0.1
     */
    SubscriptionStatus["Unknown"] = "UNKNOWN";
    /**
     * User has an active subscription.
     *
     * @since 0.0.1
     */
    SubscriptionStatus["Active"] = "ACTIVE";
    /**
     * User does not have an active subscription.
     *
     * @since 0.0.1
     */
    SubscriptionStatus["Inactive"] = "INACTIVE";
})(SubscriptionStatus || (SubscriptionStatus = {}));
/**
 * Paywall presentation result.
 *
 * @since 0.0.1
 */
export var PaywallResult;
(function (PaywallResult) {
    /**
     * User completed a purchase.
     *
     * @since 0.0.1
     */
    PaywallResult["Purchased"] = "PURCHASED";
    /**
     * User cancelled the paywall.
     *
     * @since 0.0.1
     */
    PaywallResult["Cancelled"] = "CANCELLED";
    /**
     * User restored purchases.
     *
     * @since 0.0.1
     */
    PaywallResult["Restored"] = "RESTORED";
})(PaywallResult || (PaywallResult = {}));
/**
 * Presentation result type when checking if a paywall would show.
 *
 * @since 0.0.1
 */
export var PresentationResultType;
(function (PresentationResultType) {
    /**
     * The placement was not found.
     *
     * @since 0.0.1
     */
    PresentationResultType["PlacementNotFound"] = "PLACEMENT_NOT_FOUND";
    /**
     * No audience matched for this placement.
     *
     * @since 0.0.1
     */
    PresentationResultType["NoAudienceMatch"] = "NO_AUDIENCE_MATCH";
    /**
     * A paywall would be presented.
     *
     * @since 0.0.1
     */
    PresentationResultType["Paywall"] = "PAYWALL";
    /**
     * User is in a holdout group.
     *
     * @since 0.0.1
     */
    PresentationResultType["Holdout"] = "HOLDOUT";
    /**
     * Paywall is not available.
     *
     * @since 0.0.1
     */
    PresentationResultType["PaywallNotAvailable"] = "PAYWALL_NOT_AVAILABLE";
})(PresentationResultType || (PresentationResultType = {}));
/**
 * Superwall analytics event types.
 *
 * @since 0.0.1
 */
export var SuperwallEventType;
(function (SuperwallEventType) {
    /**
     * First time user is seen.
     *
     * @since 0.0.1
     */
    SuperwallEventType["FirstSeen"] = "FIRST_SEEN";
    /**
     * App was opened.
     *
     * @since 0.0.1
     */
    SuperwallEventType["AppOpen"] = "APP_OPEN";
    /**
     * App was launched.
     *
     * @since 0.0.1
     */
    SuperwallEventType["AppLaunch"] = "APP_LAUNCH";
    /**
     * App was closed.
     *
     * @since 0.0.1
     */
    SuperwallEventType["AppClose"] = "APP_CLOSE";
    /**
     * Session started.
     *
     * @since 0.0.1
     */
    SuperwallEventType["SessionStart"] = "SESSION_START";
    /**
     * Deep link was opened.
     *
     * @since 0.0.1
     */
    SuperwallEventType["DeepLink"] = "DEEP_LINK";
    /**
     * Trigger was fired.
     *
     * @since 0.0.1
     */
    SuperwallEventType["TriggerFire"] = "TRIGGER_FIRE";
    /**
     * Paywall was opened.
     *
     * @since 0.0.1
     */
    SuperwallEventType["PaywallOpen"] = "PAYWALL_OPEN";
    /**
     * Paywall was closed.
     *
     * @since 0.0.1
     */
    SuperwallEventType["PaywallClose"] = "PAYWALL_CLOSE";
    /**
     * Paywall was declined.
     *
     * @since 0.0.1
     */
    SuperwallEventType["PaywallDecline"] = "PAYWALL_DECLINE";
    /**
     * Transaction started.
     *
     * @since 0.0.1
     */
    SuperwallEventType["TransactionStart"] = "TRANSACTION_START";
    /**
     * Transaction completed.
     *
     * @since 0.0.1
     */
    SuperwallEventType["TransactionComplete"] = "TRANSACTION_COMPLETE";
    /**
     * Transaction failed.
     *
     * @since 0.0.1
     */
    SuperwallEventType["TransactionFail"] = "TRANSACTION_FAIL";
    /**
     * Transaction was abandoned.
     *
     * @since 0.0.1
     */
    SuperwallEventType["TransactionAbandon"] = "TRANSACTION_ABANDON";
    /**
     * Transaction restore.
     *
     * @since 0.0.1
     */
    SuperwallEventType["TransactionRestore"] = "TRANSACTION_RESTORE";
    /**
     * Transaction timeout.
     *
     * @since 0.0.1
     */
    SuperwallEventType["TransactionTimeout"] = "TRANSACTION_TIMEOUT";
    /**
     * Subscription started.
     *
     * @since 0.0.1
     */
    SuperwallEventType["SubscriptionStart"] = "SUBSCRIPTION_START";
    /**
     * Free trial started.
     *
     * @since 0.0.1
     */
    SuperwallEventType["FreeTrialStart"] = "FREE_TRIAL_START";
    /**
     * Subscription status changed.
     *
     * @since 0.0.1
     */
    SuperwallEventType["SubscriptionStatusDidChange"] = "SUBSCRIPTION_STATUS_DID_CHANGE";
})(SuperwallEventType || (SuperwallEventType = {}));
//# sourceMappingURL=definitions.js.map