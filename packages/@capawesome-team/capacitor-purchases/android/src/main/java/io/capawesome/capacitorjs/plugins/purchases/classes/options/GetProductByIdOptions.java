package io.capawesome.capacitorjs.plugins.purchases.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.android.billingclient.api.BillingClient;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.purchases.classes.CustomExceptions;

public class GetProductByIdOptions {

    @Nullable
    private final String productCategory;

    @NonNull
    private final String productId;

    public GetProductByIdOptions(@NonNull PluginCall call) throws Exception {
        this.productCategory = GetProductByIdOptions.getProductCategoryFromCall(call);
        this.productId = GetProductByIdOptions.getProductIdFromCall(call);
    }

    @Nullable
    public String getProductCategory() {
        return productCategory;
    }

    @NonNull
    public String getProductId() {
        return productId;
    }

    @Nullable
    private static String getProductCategoryFromCall(@NonNull PluginCall call) {
        String productCategory = call.getString("productCategory");
        if (productCategory == null) {
            return null;
        }
        if (productCategory.equals("IN_APP")) {
            return BillingClient.ProductType.INAPP;
        } else if (productCategory.equals("SUBSCRIPTION")) {
            return BillingClient.ProductType.SUBS;
        }
        return null;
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
