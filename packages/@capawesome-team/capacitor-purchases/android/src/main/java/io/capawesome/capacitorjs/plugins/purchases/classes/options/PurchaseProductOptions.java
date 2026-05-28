package io.capawesome.capacitorjs.plugins.purchases.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.purchases.classes.CustomExceptions;

public class PurchaseProductOptions {

    @Nullable
    private final String basePlanId;

    @Nullable
    private final String offerId;

    @NonNull
    private final String productId;

    public PurchaseProductOptions(@NonNull PluginCall call) throws Exception {
        this.basePlanId = call.getString("basePlanId");
        this.offerId = call.getString("offerId");
        this.productId = PurchaseProductOptions.getProductIdFromCall(call);
    }

    @Nullable
    public String getBasePlanId() {
        return basePlanId;
    }

    @Nullable
    public String getOfferId() {
        return offerId;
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
