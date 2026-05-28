/**
 * @since 0.0.1
 */
export var Environment;
(function (Environment) {
    /**
     * Production environment.
     *
     * @since 0.0.1
     */
    Environment["Production"] = "production";
    /**
     * Sandbox environment for testing.
     *
     * @since 0.0.1
     */
    Environment["Sandbox"] = "sandbox";
})(Environment || (Environment = {}));
/**
 * @since 0.0.1
 */
export var CardInputMethod;
(function (CardInputMethod) {
    /**
     * Contactless card tap (NFC).
     *
     * @since 0.0.1
     */
    CardInputMethod["Tap"] = "TAP";
    /**
     * EMV chip card insertion.
     *
     * @since 0.0.1
     */
    CardInputMethod["Dip"] = "DIP";
    /**
     * Magnetic stripe swipe.
     *
     * @since 0.0.1
     */
    CardInputMethod["Swipe"] = "SWIPE";
    /**
     * Manually keyed card entry.
     *
     * @since 0.0.1
     */
    CardInputMethod["Keyed"] = "KEYED";
})(CardInputMethod || (CardInputMethod = {}));
/**
 * @since 0.0.1
 */
export var ProcessingMode;
(function (ProcessingMode) {
    /**
     * Automatically detect the best processing mode (online or offline).
     *
     * @since 0.0.1
     */
    ProcessingMode["AutoDetect"] = "AUTO_DETECT";
    /**
     * Process the payment online only.
     *
     * @since 0.0.1
     */
    ProcessingMode["OnlineOnly"] = "ONLINE_ONLY";
    /**
     * Allow offline payment processing.
     *
     * @since 0.0.1
     */
    ProcessingMode["OfflineOnly"] = "OFFLINE_ONLY";
})(ProcessingMode || (ProcessingMode = {}));
/**
 * @since 0.0.1
 */
export var PromptMode;
(function (PromptMode) {
    /**
     * Use the default Square payment UI.
     *
     * @since 0.0.1
     */
    PromptMode["Default"] = "DEFAULT";
    /**
     * Use a custom payment UI.
     *
     * @since 0.0.1
     */
    PromptMode["Custom"] = "CUSTOM";
})(PromptMode || (PromptMode = {}));
/**
 * @since 0.0.1
 */
export var AdditionalPaymentMethod;
(function (AdditionalPaymentMethod) {
    /**
     * Allow manually keyed card entry.
     *
     * @since 0.0.1
     */
    AdditionalPaymentMethod["Keyed"] = "KEYED";
    /**
     * Allow cash payments.
     *
     * @since 0.0.1
     */
    AdditionalPaymentMethod["Cash"] = "CASH";
})(AdditionalPaymentMethod || (AdditionalPaymentMethod = {}));
/**
 * @since 0.0.1
 */
export var DelayAction;
(function (DelayAction) {
    /**
     * Automatically complete the payment when the delay expires.
     *
     * @since 0.0.1
     */
    DelayAction["Complete"] = "COMPLETE";
    /**
     * Automatically cancel the payment when the delay expires.
     *
     * @since 0.0.1
     */
    DelayAction["Cancel"] = "CANCEL";
})(DelayAction || (DelayAction = {}));
/**
 * @since 0.0.1
 */
export var ReaderModel;
(function (ReaderModel) {
    /**
     * Square Reader for contactless and chip.
     *
     * @since 0.0.1
     */
    ReaderModel["ContactlessAndChip"] = "CONTACTLESS_AND_CHIP";
    /**
     * Square Reader for magstripe.
     *
     * @since 0.0.1
     */
    ReaderModel["Magstripe"] = "MAGSTRIPE";
    /**
     * Square Stand.
     *
     * @since 0.0.1
     */
    ReaderModel["Stand"] = "STAND";
    /**
     * Tap to Pay on iPhone.
     *
     * @since 0.1.3
     */
    ReaderModel["TapToPay"] = "TAP_TO_PAY";
    /**
     * Unknown reader model.
     *
     * @since 0.0.1
     */
    ReaderModel["Unknown"] = "UNKNOWN";
})(ReaderModel || (ReaderModel = {}));
/**
 * @since 0.0.1
 */
export var ReaderStatus;
(function (ReaderStatus) {
    /**
     * Reader is paired, connected, and ready to accept payments.
     *
     * @since 0.0.1
     */
    ReaderStatus["Ready"] = "READY";
    /**
     * Reader is connecting to Square servers.
     *
     * @since 0.0.1
     */
    ReaderStatus["ConnectingToSquare"] = "CONNECTING_TO_SQUARE";
    /**
     * Reader is connecting to the mobile device.
     *
     * @since 0.0.1
     */
    ReaderStatus["ConnectingToDevice"] = "CONNECTING_TO_DEVICE";
    /**
     * Reader has a hardware or connection error in an unrecoverable state.
     *
     * @since 0.0.1
     */
    ReaderStatus["Faulty"] = "FAULTY";
    /**
     * Reader is connected but unable to process payments.
     *
     * @since 0.0.1
     */
    ReaderStatus["ReaderUnavailable"] = "READER_UNAVAILABLE";
})(ReaderStatus || (ReaderStatus = {}));
/**
 * @since 0.0.1
 */
export var ReaderChange;
(function (ReaderChange) {
    /**
     * Reader battery started charging.
     *
     * Only available on iOS.
     *
     * @since 0.0.1
     */
    ReaderChange["BatteryDidBeginCharging"] = "BATTERY_DID_BEGIN_CHARGING";
    /**
     * Reader battery stopped charging.
     *
     * Only available on iOS.
     *
     * @since 0.0.1
     */
    ReaderChange["BatteryDidEndCharging"] = "BATTERY_DID_END_CHARGING";
    /**
     * Reader battery level changed.
     *
     * Only available on iOS.
     *
     * @since 0.0.1
     */
    ReaderChange["BatteryLevelDidChange"] = "BATTERY_LEVEL_DID_CHANGE";
    /**
     * Reader battery charging status changed.
     *
     * Only available on Android.
     *
     * @since 0.0.1
     */
    ReaderChange["BatteryCharging"] = "BATTERY_CHARGING";
    /**
     * Reader was added.
     *
     * Only available on Android.
     *
     * @since 0.0.1
     */
    ReaderChange["Added"] = "ADDED";
    /**
     * Reader was removed.
     *
     * Only available on Android.
     *
     * @since 0.0.1
     */
    ReaderChange["Removed"] = "REMOVED";
    /**
     * Reader status changed.
     *
     * @since 0.0.1
     */
    ReaderChange["StatusDidChange"] = "STATUS_DID_CHANGE";
})(ReaderChange || (ReaderChange = {}));
/**
 * @since 0.0.1
 */
export var UnavailableReason;
(function (UnavailableReason) {
    /**
     * Bluetooth connection issue.
     *
     * Only available on iOS.
     *
     * @since 0.0.1
     */
    UnavailableReason["BluetoothError"] = "BLUETOOTH_ERROR";
    /**
     * Bluetooth failure.
     *
     * Only available on Android.
     *
     * @since 0.0.1
     */
    UnavailableReason["BluetoothFailure"] = "BLUETOOTH_FAILURE";
    /**
     * Bluetooth is disabled.
     *
     * Only available on Android.
     *
     * @since 0.0.1
     */
    UnavailableReason["BluetoothDisabled"] = "BLUETOOTH_DISABLED";
    /**
     * Reader firmware is updating.
     *
     * Only available on iOS.
     *
     * @since 0.0.1
     */
    UnavailableReason["FirmwareUpdate"] = "FIRMWARE_UPDATE";
    /**
     * Blocking firmware update.
     *
     * Only available on Android.
     *
     * @since 0.0.1
     */
    UnavailableReason["BlockingUpdate"] = "BLOCKING_UPDATE";
    /**
     * Reader is unavailable offline.
     *
     * Only available on Android.
     *
     * @since 0.0.1
     */
    UnavailableReason["ReaderUnavailableOffline"] = "READER_UNAVAILABLE_OFFLINE";
    /**
     * Device is in developer mode.
     *
     * Only available on Android.
     *
     * @since 0.0.1
     */
    UnavailableReason["DeviceDeveloperMode"] = "DEVICE_DEVELOPER_MODE";
    /**
     * Unknown reason.
     *
     * @since 0.0.1
     */
    UnavailableReason["Unknown"] = "UNKNOWN";
})(UnavailableReason || (UnavailableReason = {}));
/**
 * @since 0.0.1
 */
export var PaymentType;
(function (PaymentType) {
    /**
     * Payment processed online.
     *
     * @since 0.0.1
     */
    PaymentType["Online"] = "ONLINE";
    /**
     * Payment processed offline.
     *
     * @since 0.0.1
     */
    PaymentType["Offline"] = "OFFLINE";
})(PaymentType || (PaymentType = {}));
/**
 * @since 0.0.1
 */
export var PaymentStatus;
(function (PaymentStatus) {
    /**
     * Payment was completed successfully.
     *
     * @since 0.0.1
     */
    PaymentStatus["Completed"] = "COMPLETED";
    /**
     * Payment was approved but not yet completed.
     *
     * @since 0.0.1
     */
    PaymentStatus["Approved"] = "APPROVED";
    /**
     * Payment was canceled.
     *
     * @since 0.0.1
     */
    PaymentStatus["Canceled"] = "CANCELED";
    /**
     * Payment failed.
     *
     * @since 0.0.1
     */
    PaymentStatus["Failed"] = "FAILED";
    /**
     * Payment is pending.
     *
     * @since 0.0.1
     */
    PaymentStatus["Pending"] = "PENDING";
})(PaymentStatus || (PaymentStatus = {}));
/**
 * @since 0.0.1
 */
export var CardBrand;
(function (CardBrand) {
    /**
     * Visa card.
     *
     * @since 0.0.1
     */
    CardBrand["Visa"] = "VISA";
    /**
     * Mastercard.
     *
     * @since 0.0.1
     */
    CardBrand["Mastercard"] = "MASTERCARD";
    /**
     * American Express card.
     *
     * @since 0.0.1
     */
    CardBrand["AmericanExpress"] = "AMERICAN_EXPRESS";
    /**
     * Discover card.
     *
     * @since 0.0.1
     */
    CardBrand["Discover"] = "DISCOVER";
    /**
     * Discover Diners card.
     *
     * @since 0.0.1
     */
    CardBrand["DiscoverDiners"] = "DISCOVER_DINERS";
    /**
     * JCB card.
     *
     * @since 0.0.1
     */
    CardBrand["Jcb"] = "JCB";
    /**
     * UnionPay card.
     *
     * @since 0.0.1
     */
    CardBrand["UnionPay"] = "UNION_PAY";
    /**
     * Interac card.
     *
     * @since 0.0.1
     */
    CardBrand["Interac"] = "INTERAC";
    /**
     * Eftpos card.
     *
     * @since 0.0.1
     */
    CardBrand["Eftpos"] = "EFTPOS";
    /**
     * Other or unknown card brand.
     *
     * @since 0.0.1
     */
    CardBrand["Other"] = "OTHER";
})(CardBrand || (CardBrand = {}));
/**
 * @since 0.0.1
 */
export var ErrorCode;
(function (ErrorCode) {
    /**
     * The location ID is missing.
     *
     * @since 0.0.1
     */
    ErrorCode["LocationIdMissing"] = "LOCATION_ID_MISSING";
    /**
     * The access token is missing.
     *
     * @since 0.0.1
     */
    ErrorCode["AccessTokenMissing"] = "ACCESS_TOKEN_MISSING";
    /**
     * The serial number is missing.
     *
     * @since 0.0.1
     */
    ErrorCode["SerialNumberMissing"] = "SERIAL_NUMBER_MISSING";
    /**
     * The payment parameters are missing.
     *
     * @since 0.0.1
     */
    ErrorCode["PaymentParametersMissing"] = "PAYMENT_PARAMETERS_MISSING";
    /**
     * The prompt parameters are missing.
     *
     * @since 0.0.1
     */
    ErrorCode["PromptParametersMissing"] = "PROMPT_PARAMETERS_MISSING";
    /**
     * The amount money is missing.
     *
     * @since 0.0.1
     */
    ErrorCode["AmountMoneyMissing"] = "AMOUNT_MONEY_MISSING";
    /**
     * The payment attempt ID is missing.
     *
     * @since 0.0.1
     */
    ErrorCode["PaymentAttemptIdMissing"] = "PAYMENT_ATTEMPT_ID_MISSING";
    /**
     * The SDK is not initialized.
     *
     * @since 0.0.1
     */
    ErrorCode["NotInitialized"] = "NOT_INITIALIZED";
    /**
     * The SDK is not authorized.
     *
     * @since 0.0.1
     */
    ErrorCode["NotAuthorized"] = "NOT_AUTHORIZED";
    /**
     * A pairing process is already in progress.
     *
     * @since 0.0.1
     */
    ErrorCode["PairingAlreadyInProgress"] = "PAIRING_ALREADY_IN_PROGRESS";
    /**
     * No payment is in progress.
     *
     * @since 0.0.1
     */
    ErrorCode["NoPaymentInProgress"] = "NO_PAYMENT_IN_PROGRESS";
    /**
     * Reader not found.
     *
     * @since 0.0.1
     */
    ErrorCode["ReaderNotFound"] = "READER_NOT_FOUND";
})(ErrorCode || (ErrorCode = {}));
//# sourceMappingURL=definitions.js.map