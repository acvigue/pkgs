package io.capawesome.capacitorjs.plugins.purchases.classes.results;

import androidx.annotation.NonNull;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.ProductDetails;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.Result;
import java.util.List;

public class Product implements Result {

    @NonNull
    private final String id;

    @NonNull
    private final String displayName;

    @NonNull
    private final String description;

    @NonNull
    private final String displayPrice;

    private final double price;

    @NonNull
    private final String currencyCode;

    @NonNull
    private final String type;

    public Product(@NonNull ProductDetails productDetails) throws Exception {
        this.id = productDetails.getProductId();
        this.displayName = productDetails.getName();
        this.description = productDetails.getDescription();

        String productType = productDetails.getProductType();

        if (BillingClient.ProductType.INAPP.equals(productType)) {
            // One-time purchase
            ProductDetails.OneTimePurchaseOfferDetails offerDetails = productDetails.getOneTimePurchaseOfferDetails();
            if (offerDetails == null) {
                throw new Exception("OneTimePurchaseOfferDetails not found for INAPP product");
            }
            this.displayPrice = offerDetails.getFormattedPrice();
            this.price = offerDetails.getPriceAmountMicros() / 1_000_000.0;
            this.currencyCode = offerDetails.getPriceCurrencyCode();
            // Android cannot distinguish between consumable and non-consumable, default to NON_CONSUMABLE
            this.type = "NON_CONSUMABLE";
        } else if (BillingClient.ProductType.SUBS.equals(productType)) {
            // Subscription
            List<ProductDetails.SubscriptionOfferDetails> subscriptionOfferDetails = productDetails.getSubscriptionOfferDetails();
            if (subscriptionOfferDetails == null || subscriptionOfferDetails.isEmpty()) {
                throw new Exception("SubscriptionOfferDetails not found for SUBS product");
            }
            ProductDetails.SubscriptionOfferDetails offerDetails = subscriptionOfferDetails.get(0);
            List<ProductDetails.PricingPhase> pricingPhases = offerDetails.getPricingPhases().getPricingPhaseList();
            if (pricingPhases.isEmpty()) {
                throw new Exception("Pricing phases not found for subscription");
            }
            ProductDetails.PricingPhase pricingPhase = pricingPhases.get(pricingPhases.size() - 1);
            this.displayPrice = pricingPhase.getFormattedPrice();
            this.price = pricingPhase.getPriceAmountMicros() / 1_000_000.0;
            this.currencyCode = pricingPhase.getPriceCurrencyCode();
            this.type = "AUTO_RENEWABLE_SUBSCRIPTION";
        } else {
            throw new Exception("Unknown product type: " + productType);
        }
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("id", id);
        result.put("displayName", displayName);
        result.put("description", description);
        result.put("displayPrice", displayPrice);
        result.put("price", price);
        result.put("currencyCode", currencyCode);
        result.put("type", type);
        return result;
    }
}
