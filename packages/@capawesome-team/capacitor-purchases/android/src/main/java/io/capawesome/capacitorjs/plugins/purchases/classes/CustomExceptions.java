package io.capawesome.capacitorjs.plugins.purchases.classes;

public class CustomExceptions {

    public static final CustomException BILLING_CLIENT_DISCONNECTED = new CustomException(null, "Billing client is not connected.");

    public static final CustomException BILLING_CLIENT_UNAVAILABLE = new CustomException(null, "Billing client is unavailable.");

    public static final CustomException OFFER_NOT_FOUND = new CustomException(
        null,
        "No matching offer found for the specified basePlanId and offerId."
    );

    public static final CustomException PENDING = new CustomException("PENDING", "Operation is pending.");

    public static final CustomException PRODUCT_ID_MISSING = new CustomException(null, "productId must be provided.");

    public static final CustomException PRODUCT_IDS_MISSING = new CustomException(null, "productIds must be provided.");

    public static final CustomException PRODUCT_NOT_FOUND = new CustomException(null, "Product not found.");

    public static final CustomException PURCHASE_TOKEN_MISSING = new CustomException(null, "Purchase token not found.");

    public static final CustomException TRANSACTION_ID_MISSING = new CustomException(null, "transactionId must be provided.");

    public static final CustomException TRANSACTION_NOT_FOUND = new CustomException(null, "Transaction not found.");

    public static final CustomException UNAVAILABLE = new CustomException("UNAVAILABLE", "Not available on this device.");

    public static final CustomException UNKNOWN_ERROR = new CustomException(null, "An unknown error occurred.");

    public static final CustomException USER_CANCELED = new CustomException("USER_CANCELED", "User canceled the operation.");
}
