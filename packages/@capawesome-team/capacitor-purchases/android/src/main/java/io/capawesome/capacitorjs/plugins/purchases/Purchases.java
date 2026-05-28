package io.capawesome.capacitorjs.plugins.purchases;

import android.app.Activity;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;
import com.getcapacitor.Logger;
import io.capawesome.capacitorjs.plugins.purchases.classes.CustomExceptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.Transaction;
import io.capawesome.capacitorjs.plugins.purchases.classes.options.FinishTransactionOptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.options.GetProductByIdOptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.options.GetProductsByIdsOptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.options.IsIntroOfferAvailableForProductOptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.options.PurchaseProductOptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.GetCurrentTransactionsResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.GetProductByIdResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.GetProductsByIdsResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.GetUnfinishedTransactionsResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.IsAvailableResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.IsIntroOfferAvailableForProductResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.Product;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.PurchaseProductResult;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.NonEmptyCallback;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.NonEmptyResultCallback;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Purchases implements PurchasesUpdatedListener {

    private static final String TAG = "Purchases";

    @Nullable
    private BillingClient billingClient;

    @NonNull
    private final PurchasesPlugin plugin;

    @NonNull
    private final Map<String, Purchase> purchaseCache = new HashMap<>();

    @Nullable
    private NonEmptyResultCallback<PurchaseProductResult> purchaseProductCallback;

    public Purchases(@NonNull PurchasesPlugin plugin) {
        this.plugin = plugin;
        initializeBillingClient();
    }

    public void finishTransaction(@NonNull FinishTransactionOptions options, @NonNull EmptyCallback callback) {
        try {
            ensureBillingClientConnected(
                new EmptyCallback() {
                    @Override
                    public void success() {
                        handleFinishTransaction(options, callback);
                    }

                    @Override
                    public void error(Exception exception) {
                        callback.error(exception);
                    }
                }
            );
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void getCurrentTransactions(@NonNull NonEmptyResultCallback<GetCurrentTransactionsResult> callback) {
        try {
            ensureBillingClientConnected(
                new EmptyCallback() {
                    @Override
                    public void success() {
                        handleGetCurrentTransactions(callback);
                    }

                    @Override
                    public void error(Exception exception) {
                        callback.error(exception);
                    }
                }
            );
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void getUnfinishedTransactions(@NonNull NonEmptyResultCallback<GetUnfinishedTransactionsResult> callback) {
        try {
            ensureBillingClientConnected(
                new EmptyCallback() {
                    @Override
                    public void success() {
                        handleGetUnfinishedTransactions(callback);
                    }

                    @Override
                    public void error(Exception exception) {
                        callback.error(exception);
                    }
                }
            );
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void isAvailable(@NonNull NonEmptyResultCallback<IsAvailableResult> callback) {
        try {
            ensureBillingClientConnected(
                new EmptyCallback() {
                    @Override
                    public void success() {
                        callback.success(new IsAvailableResult(true));
                    }

                    @Override
                    public void error(Exception exception) {
                        callback.success(new IsAvailableResult(false));
                    }
                }
            );
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void getProductById(@NonNull GetProductByIdOptions options, @NonNull NonEmptyResultCallback<GetProductByIdResult> callback) {
        try {
            ensureBillingClientConnected(
                new EmptyCallback() {
                    @Override
                    public void success() {
                        handleGetProductById(options, callback);
                    }

                    @Override
                    public void error(Exception exception) {
                        callback.error(exception);
                    }
                }
            );
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void getProductsByIds(
        @NonNull GetProductsByIdsOptions options,
        @NonNull NonEmptyResultCallback<GetProductsByIdsResult> callback
    ) {
        try {
            ensureBillingClientConnected(
                new EmptyCallback() {
                    @Override
                    public void success() {
                        handleGetProductsByIds(options, callback);
                    }

                    @Override
                    public void error(Exception exception) {
                        callback.error(exception);
                    }
                }
            );
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void isIntroOfferAvailableForProduct(
        @NonNull IsIntroOfferAvailableForProductOptions options,
        @NonNull NonEmptyResultCallback<IsIntroOfferAvailableForProductResult> callback
    ) {
        try {
            ensureBillingClientConnected(
                new EmptyCallback() {
                    @Override
                    public void success() {
                        handleIsIntroOfferAvailableForProduct(options, callback);
                    }

                    @Override
                    public void error(Exception exception) {
                        callback.error(exception);
                    }
                }
            );
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void purchaseProduct(@NonNull PurchaseProductOptions options, @NonNull NonEmptyResultCallback<PurchaseProductResult> callback) {
        try {
            ensureBillingClientConnected(
                new EmptyCallback() {
                    @Override
                    public void success() {
                        handlePurchaseProduct(options, callback);
                    }

                    @Override
                    public void error(Exception exception) {
                        callback.error(exception);
                    }
                }
            );
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void syncTransactions(@NonNull EmptyCallback callback) {
        try {
            ensureBillingClientConnected(
                new EmptyCallback() {
                    @Override
                    public void success() {
                        handleSyncTransactions(callback);
                    }

                    @Override
                    public void error(Exception exception) {
                        callback.error(exception);
                    }
                }
            );
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult billingResult, @Nullable List<Purchase> purchases) {
        NonEmptyResultCallback<PurchaseProductResult> callback = purchaseProductCallback;
        if (callback == null) {
            return;
        }
        purchaseProductCallback = null;

        int responseCode = billingResult.getResponseCode();
        if (responseCode == BillingClient.BillingResponseCode.OK && purchases != null && !purchases.isEmpty()) {
            Purchase purchase = purchases.get(0);
            cachePurchase(purchase);
            Transaction transaction = new Transaction(purchase);
            callback.success(new PurchaseProductResult(transaction));
        } else if (responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            callback.error(CustomExceptions.USER_CANCELED);
        } else {
            Logger.debug(TAG, "Purchase failed with response code: " + responseCode);
            callback.error(CustomExceptions.UNKNOWN_ERROR);
        }
    }

    private void cachePurchase(@NonNull Purchase purchase) {
        String orderId = purchase.getOrderId();
        if (orderId != null) {
            purchaseCache.put(orderId, purchase);
        }
    }

    private void ensureBillingClientConnected(@NonNull EmptyCallback callback) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        if (billingClient.isReady()) {
            callback.success();
            return;
        }

        billingClient.startConnection(
            new BillingClientStateListener() {
                @Override
                public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        callback.success();
                    } else {
                        Logger.debug(TAG, "Billing client connection failed with response code: " + billingResult.getResponseCode());
                        callback.error(CustomExceptions.BILLING_CLIENT_DISCONNECTED);
                    }
                }

                @Override
                public void onBillingServiceDisconnected() {
                    callback.error(CustomExceptions.BILLING_CLIENT_DISCONNECTED);
                }
            }
        );
    }

    private void handleFinishTransaction(@NonNull FinishTransactionOptions options, @NonNull EmptyCallback callback) {
        String transactionId = options.getTransactionId();
        Purchase purchase = purchaseCache.get(transactionId);

        if (purchase == null) {
            callback.error(CustomExceptions.TRANSACTION_NOT_FOUND);
            return;
        }

        if (purchase.getPurchaseState() != Purchase.PurchaseState.PURCHASED) {
            callback.error(CustomExceptions.TRANSACTION_NOT_FOUND);
            return;
        }

        if (purchase.isAcknowledged()) {
            callback.success();
            return;
        }

        // Query product details to determine if it's a consumable
        List<String> productIds = purchase.getProducts();
        if (productIds.isEmpty()) {
            callback.error(CustomExceptions.PRODUCT_NOT_FOUND);
            return;
        }

        String productId = productIds.get(0);
        queryProductDetails(
            productId,
            new NonEmptyCallback<ProductDetails>() {
                @Override
                public void success(@NonNull ProductDetails productDetails) {
                    String productType = productDetails.getProductType();
                    if (BillingClient.ProductType.INAPP.equals(productType)) {
                        // For in-app products, we'll consume them to allow repurchase (treating as consumables)
                        consumePurchase(purchase, callback);
                    } else {
                        // For subscriptions, acknowledge them
                        acknowledgePurchase(purchase, callback);
                    }
                }

                @Override
                public void error(Exception exception) {
                    // If we can't determine the product type, default to acknowledging
                    acknowledgePurchase(purchase, callback);
                }
            }
        );
    }

    private void handleGetCurrentTransactions(@NonNull NonEmptyResultCallback<GetCurrentTransactionsResult> callback) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        List<Transaction> allTransactions = new ArrayList<>();

        // Query in-app purchases
        QueryPurchasesParams inAppParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build();

        billingClient.queryPurchasesAsync(
            inAppParams,
            new PurchasesResponseListener() {
                @Override
                public void onQueryPurchasesResponse(@NonNull BillingResult billingResult, @NonNull List<Purchase> purchases) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        for (Purchase purchase : purchases) {
                            if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                                cachePurchase(purchase);
                                allTransactions.add(new Transaction(purchase));
                            }
                        }

                        // Query subscriptions
                        QueryPurchasesParams subsParams = QueryPurchasesParams.newBuilder()
                            .setProductType(BillingClient.ProductType.SUBS)
                            .build();

                        billingClient.queryPurchasesAsync(
                            subsParams,
                            new PurchasesResponseListener() {
                                @Override
                                public void onQueryPurchasesResponse(
                                    @NonNull BillingResult billingResult,
                                    @NonNull List<Purchase> purchases
                                ) {
                                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                                        for (Purchase purchase : purchases) {
                                            if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                                                cachePurchase(purchase);
                                                allTransactions.add(new Transaction(purchase));
                                            }
                                        }
                                        callback.success(new GetCurrentTransactionsResult(allTransactions));
                                    } else {
                                        callback.error(CustomExceptions.UNKNOWN_ERROR);
                                    }
                                }
                            }
                        );
                    } else {
                        callback.error(CustomExceptions.UNKNOWN_ERROR);
                    }
                }
            }
        );
    }

    private void handleGetUnfinishedTransactions(@NonNull NonEmptyResultCallback<GetUnfinishedTransactionsResult> callback) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        List<Transaction> unfinishedTransactions = new ArrayList<>();

        // Query in-app purchases
        QueryPurchasesParams inAppParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build();

        billingClient.queryPurchasesAsync(
            inAppParams,
            new PurchasesResponseListener() {
                @Override
                public void onQueryPurchasesResponse(@NonNull BillingResult billingResult, @NonNull List<Purchase> purchases) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        for (Purchase purchase : purchases) {
                            if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged()) {
                                cachePurchase(purchase);
                                unfinishedTransactions.add(new Transaction(purchase));
                            }
                        }

                        // Query subscriptions
                        QueryPurchasesParams subsParams = QueryPurchasesParams.newBuilder()
                            .setProductType(BillingClient.ProductType.SUBS)
                            .build();

                        billingClient.queryPurchasesAsync(
                            subsParams,
                            new PurchasesResponseListener() {
                                @Override
                                public void onQueryPurchasesResponse(
                                    @NonNull BillingResult billingResult,
                                    @NonNull List<Purchase> purchases
                                ) {
                                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                                        for (Purchase purchase : purchases) {
                                            if (
                                                purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED &&
                                                !purchase.isAcknowledged()
                                            ) {
                                                cachePurchase(purchase);
                                                unfinishedTransactions.add(new Transaction(purchase));
                                            }
                                        }
                                        callback.success(new GetUnfinishedTransactionsResult(unfinishedTransactions));
                                    } else {
                                        callback.error(CustomExceptions.UNKNOWN_ERROR);
                                    }
                                }
                            }
                        );
                    } else {
                        callback.error(CustomExceptions.UNKNOWN_ERROR);
                    }
                }
            }
        );
    }

    private void handleGetProductById(
        @NonNull GetProductByIdOptions options,
        @NonNull NonEmptyResultCallback<GetProductByIdResult> callback
    ) {
        String productId = options.getProductId();
        String productCategory = options.getProductCategory();

        queryProductDetails(
            productId,
            productCategory,
            new NonEmptyCallback<ProductDetails>() {
                @Override
                public void success(@NonNull ProductDetails productDetails) {
                    try {
                        Product product = new Product(productDetails);
                        callback.success(new GetProductByIdResult(product));
                    } catch (Exception exception) {
                        callback.error(exception);
                    }
                }

                @Override
                public void error(Exception exception) {
                    callback.error(exception);
                }
            }
        );
    }

    private void handleGetProductsByIds(
        @NonNull GetProductsByIdsOptions options,
        @NonNull NonEmptyResultCallback<GetProductsByIdsResult> callback
    ) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        List<String> productIds = options.getProductIds();
        String productCategory = options.getProductCategory();
        List<Product> products = new ArrayList<>();

        boolean queryInApp = productCategory == null || BillingClient.ProductType.INAPP.equals(productCategory);
        boolean querySubs = productCategory == null || BillingClient.ProductType.SUBS.equals(productCategory);

        if (queryInApp) {
            QueryProductDetailsParams inAppParams = buildProductDetailsParams(productIds, BillingClient.ProductType.INAPP);

            billingClient.queryProductDetailsAsync(inAppParams, (inAppBillingResult, inAppProductDetailsResult) -> {
                if (inAppBillingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && inAppProductDetailsResult != null) {
                    products.addAll(parseProductDetailsList(inAppProductDetailsResult.getProductDetailsList()));
                }

                if (querySubs) {
                    querySubscriptionProducts(productIds, products, callback);
                } else {
                    callback.success(new GetProductsByIdsResult(products));
                }
            });
        } else if (querySubs) {
            querySubscriptionProducts(productIds, products, callback);
        } else {
            callback.success(new GetProductsByIdsResult(products));
        }
    }

    private void querySubscriptionProducts(
        @NonNull List<String> productIds,
        @NonNull List<Product> products,
        @NonNull NonEmptyResultCallback<GetProductsByIdsResult> callback
    ) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        QueryProductDetailsParams subsParams = buildProductDetailsParams(productIds, BillingClient.ProductType.SUBS);

        billingClient.queryProductDetailsAsync(subsParams, (subsBillingResult, subsProductDetailsResult) -> {
            if (subsBillingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && subsProductDetailsResult != null) {
                products.addAll(parseProductDetailsList(subsProductDetailsResult.getProductDetailsList()));
            }

            callback.success(new GetProductsByIdsResult(products));
        });
    }

    private void handleIsIntroOfferAvailableForProduct(
        @NonNull IsIntroOfferAvailableForProductOptions options,
        @NonNull NonEmptyResultCallback<IsIntroOfferAvailableForProductResult> callback
    ) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        String productId = options.getProductId();

        // Query product as subscription
        QueryProductDetailsParams.Product product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(productId)
            .setProductType(BillingClient.ProductType.SUBS)
            .build();

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
            .setProductList(Collections.singletonList(product))
            .build();

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsResult) -> {
            if (billingResult.getResponseCode() != BillingClient.BillingResponseCode.OK) {
                callback.error(new Exception("Failed to query product details"));
                return;
            }
            List<ProductDetails> productDetailsList = productDetailsResult != null
                ? productDetailsResult.getProductDetailsList()
                : new ArrayList<>();
            if (productDetailsList.isEmpty()) {
                // Product not found as subscription, return false gracefully
                callback.success(new IsIntroOfferAvailableForProductResult(false));
                return;
            }

            ProductDetails productDetails = productDetailsList.get(0);
            boolean isIntroOfferAvailable = hasIntroductoryOffer(productDetails);
            callback.success(new IsIntroOfferAvailableForProductResult(isIntroOfferAvailable));
        });
    }

    private void handlePurchaseProduct(
        @NonNull PurchaseProductOptions options,
        @NonNull NonEmptyResultCallback<PurchaseProductResult> callback
    ) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        String productId = options.getProductId();

        queryProductDetails(
            productId,
            new NonEmptyCallback<ProductDetails>() {
                @Override
                public void success(@NonNull ProductDetails productDetails) {
                    launchBillingFlow(productDetails, options, callback);
                }

                @Override
                public void error(Exception exception) {
                    callback.error(exception);
                }
            }
        );
    }

    private void handleSyncTransactions(@NonNull EmptyCallback callback) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        // Query in-app purchases
        QueryPurchasesParams inAppParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build();

        billingClient.queryPurchasesAsync(
            inAppParams,
            new PurchasesResponseListener() {
                @Override
                public void onQueryPurchasesResponse(@NonNull BillingResult billingResult, @NonNull List<Purchase> purchases) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        for (Purchase purchase : purchases) {
                            cachePurchase(purchase);
                        }

                        // Query subscriptions
                        QueryPurchasesParams subsParams = QueryPurchasesParams.newBuilder()
                            .setProductType(BillingClient.ProductType.SUBS)
                            .build();

                        billingClient.queryPurchasesAsync(
                            subsParams,
                            new PurchasesResponseListener() {
                                @Override
                                public void onQueryPurchasesResponse(
                                    @NonNull BillingResult billingResult,
                                    @NonNull List<Purchase> purchases
                                ) {
                                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                                        for (Purchase purchase : purchases) {
                                            cachePurchase(purchase);
                                        }
                                        callback.success();
                                    } else {
                                        callback.error(CustomExceptions.UNKNOWN_ERROR);
                                    }
                                }
                            }
                        );
                    } else {
                        callback.error(CustomExceptions.UNKNOWN_ERROR);
                    }
                }
            }
        );
    }

    private void initializeBillingClient() {
        Activity activity = plugin.getActivity();
        if (activity == null) {
            return;
        }

        PendingPurchasesParams pendingPurchasesParams = PendingPurchasesParams.newBuilder().enableOneTimeProducts().build();

        billingClient = BillingClient.newBuilder(activity).setListener(this).enablePendingPurchases(pendingPurchasesParams).build();
    }

    private void acknowledgePurchase(@NonNull Purchase purchase, @NonNull EmptyCallback callback) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        AcknowledgePurchaseParams params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.getPurchaseToken()).build();

        billingClient.acknowledgePurchase(params, billingResult -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                callback.success();
            } else {
                Logger.debug(TAG, "Acknowledge purchase failed with response code: " + billingResult.getResponseCode());
                callback.error(CustomExceptions.UNKNOWN_ERROR);
            }
        });
    }

    @NonNull
    private QueryProductDetailsParams buildProductDetailsParams(@NonNull List<String> productIds, @NonNull String productType) {
        List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
        for (String productId : productIds) {
            productList.add(QueryProductDetailsParams.Product.newBuilder().setProductId(productId).setProductType(productType).build());
        }
        return QueryProductDetailsParams.newBuilder().setProductList(productList).build();
    }

    private void consumePurchase(@NonNull Purchase purchase, @NonNull EmptyCallback callback) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        ConsumeParams params = ConsumeParams.newBuilder().setPurchaseToken(purchase.getPurchaseToken()).build();

        billingClient.consumeAsync(params, (billingResult, purchaseToken) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                callback.success();
            } else {
                Logger.debug(TAG, "Consume purchase failed with response code: " + billingResult.getResponseCode());
                callback.error(CustomExceptions.UNKNOWN_ERROR);
            }
        });
    }

    private boolean hasIntroductoryOffer(@NonNull ProductDetails productDetails) {
        List<ProductDetails.SubscriptionOfferDetails> offers = productDetails.getSubscriptionOfferDetails();
        if (offers == null) {
            return false;
        }
        for (ProductDetails.SubscriptionOfferDetails offer : offers) {
            List<ProductDetails.PricingPhase> pricingPhases = offer.getPricingPhases().getPricingPhaseList();
            if (pricingPhases.size() > 1) {
                return true;
            }
        }
        return false;
    }

    private void launchBillingFlow(
        @NonNull ProductDetails productDetails,
        @NonNull PurchaseProductOptions options,
        @NonNull NonEmptyResultCallback<PurchaseProductResult> callback
    ) {
        Activity activity = plugin.getActivity();
        if (activity == null || billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        purchaseProductCallback = callback;

        BillingFlowParams.ProductDetailsParams.Builder productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails);

        // For subscriptions, we need to set an offer token
        if (BillingClient.ProductType.SUBS.equals(productDetails.getProductType())) {
            List<ProductDetails.SubscriptionOfferDetails> subscriptionOfferDetails = productDetails.getSubscriptionOfferDetails();
            if (subscriptionOfferDetails != null && !subscriptionOfferDetails.isEmpty()) {
                ProductDetails.SubscriptionOfferDetails matchedOffer = findMatchingOffer(
                    subscriptionOfferDetails,
                    options.getBasePlanId(),
                    options.getOfferId()
                );
                if (matchedOffer == null) {
                    purchaseProductCallback = null;
                    callback.error(CustomExceptions.OFFER_NOT_FOUND);
                    return;
                }
                productDetailsParamsBuilder.setOfferToken(matchedOffer.getOfferToken());
            }
        }

        List<BillingFlowParams.ProductDetailsParams> productDetailsParamsList = new ArrayList<>();
        productDetailsParamsList.add(productDetailsParamsBuilder.build());

        BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder().setProductDetailsParamsList(productDetailsParamsList).build();

        BillingResult billingResult = billingClient.launchBillingFlow(activity, billingFlowParams);

        if (billingResult.getResponseCode() != BillingClient.BillingResponseCode.OK) {
            Logger.debug(TAG, "Launch billing flow failed with response code: " + billingResult.getResponseCode());
            purchaseProductCallback = null;
            callback.error(CustomExceptions.UNKNOWN_ERROR);
        }
    }

    @Nullable
    private ProductDetails.SubscriptionOfferDetails findMatchingOffer(
        @NonNull List<ProductDetails.SubscriptionOfferDetails> offers,
        @Nullable String basePlanId,
        @Nullable String offerId
    ) {
        if (basePlanId == null && offerId == null) {
            return offers.get(0);
        }
        for (ProductDetails.SubscriptionOfferDetails offer : offers) {
            boolean basePlanMatches = basePlanId == null || basePlanId.equals(offer.getBasePlanId());
            boolean offerMatches = offerId == null || offerId.equals(offer.getOfferId());
            if (basePlanMatches && offerMatches) {
                return offer;
            }
        }
        return null;
    }

    @NonNull
    private List<Product> parseProductDetailsList(@Nullable List<ProductDetails> productDetailsList) {
        List<Product> products = new ArrayList<>();
        if (productDetailsList != null) {
            for (ProductDetails productDetails : productDetailsList) {
                try {
                    products.add(new Product(productDetails));
                } catch (Exception e) {
                    Logger.debug(TAG, "Failed to parse product: " + productDetails.getProductId());
                }
            }
        }
        return products;
    }

    private void queryProductDetails(@NonNull String productId, @NonNull NonEmptyCallback<ProductDetails> callback) {
        queryProductDetails(productId, null, callback);
    }

    private void queryProductDetails(
        @NonNull String productId,
        @Nullable String productCategory,
        @NonNull NonEmptyCallback<ProductDetails> callback
    ) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        // If specific category is provided, only query that category
        if (BillingClient.ProductType.INAPP.equals(productCategory)) {
            queryProductDetailsByType(productId, BillingClient.ProductType.INAPP, callback);
            return;
        }

        if (BillingClient.ProductType.SUBS.equals(productCategory)) {
            queryProductDetailsByType(productId, BillingClient.ProductType.SUBS, callback);
            return;
        }

        // No category specified, try querying as in-app product first
        QueryProductDetailsParams params = buildProductDetailsParams(Collections.singletonList(productId), BillingClient.ProductType.INAPP);

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsResult) -> {
            List<ProductDetails> productDetailsList = productDetailsResult != null
                ? productDetailsResult.getProductDetailsList()
                : new ArrayList<>();
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && !productDetailsList.isEmpty()) {
                callback.success(productDetailsList.get(0));
            } else {
                // Try querying as subscription
                QueryProductDetailsParams subsParams = buildProductDetailsParams(
                    Collections.singletonList(productId),
                    BillingClient.ProductType.SUBS
                );

                billingClient.queryProductDetailsAsync(subsParams, (subBillingResult, subProductDetailsResult) -> {
                    List<ProductDetails> subProductDetailsList = subProductDetailsResult != null
                        ? subProductDetailsResult.getProductDetailsList()
                        : new ArrayList<>();
                    if (subBillingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && !subProductDetailsList.isEmpty()) {
                        callback.success(subProductDetailsList.get(0));
                    } else {
                        Logger.debug(TAG, "Product not found: " + productId);
                        callback.error(CustomExceptions.PRODUCT_NOT_FOUND);
                    }
                });
            }
        });
    }

    private void queryProductDetailsByType(
        @NonNull String productId,
        @NonNull String productType,
        @NonNull NonEmptyCallback<ProductDetails> callback
    ) {
        if (billingClient == null) {
            callback.error(CustomExceptions.BILLING_CLIENT_UNAVAILABLE);
            return;
        }

        QueryProductDetailsParams params = buildProductDetailsParams(Collections.singletonList(productId), productType);

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsResult) -> {
            List<ProductDetails> productDetailsList = productDetailsResult != null
                ? productDetailsResult.getProductDetailsList()
                : new ArrayList<>();
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && !productDetailsList.isEmpty()) {
                callback.success(productDetailsList.get(0));
            } else {
                Logger.debug(TAG, "Product not found: " + productId);
                callback.error(CustomExceptions.PRODUCT_NOT_FOUND);
            }
        });
    }
}
