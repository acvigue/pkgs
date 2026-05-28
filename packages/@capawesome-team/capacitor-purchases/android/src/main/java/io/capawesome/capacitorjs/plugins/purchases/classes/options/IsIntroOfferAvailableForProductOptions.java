package io.capawesome.capacitorjs.plugins.purchases.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.purchases.classes.CustomExceptions;

public class IsIntroOfferAvailableForProductOptions {

    @NonNull
    private final String productId;

    public IsIntroOfferAvailableForProductOptions(@NonNull PluginCall call) throws Exception {
        this.productId = IsIntroOfferAvailableForProductOptions.getProductIdFromCall(call);
    }

    @NonNull
    public String getProductId() {
        return productId;
    }

    @NonNull
    private static String getProductIdFromCall(@NonNull PluginCall call) throws Exception {
        String productId = call.getString("productId");
        if (productId == null) {
            throw CustomExceptions.PRODUCT_ID_MISSING;
        }
        return productId;
    }
}
