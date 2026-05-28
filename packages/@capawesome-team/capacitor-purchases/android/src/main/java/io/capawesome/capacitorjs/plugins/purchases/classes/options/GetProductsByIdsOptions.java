package io.capawesome.capacitorjs.plugins.purchases.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.android.billingclient.api.BillingClient;
import com.getcapacitor.JSArray;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.purchases.classes.CustomExceptions;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONException;

public class GetProductsByIdsOptions {

    @Nullable
    private final String productCategory;

    @NonNull
    private final List<String> productIds;

    public GetProductsByIdsOptions(@NonNull PluginCall call) throws Exception {
        this.productCategory = GetProductsByIdsOptions.getProductCategoryFromCall(call);
        this.productIds = GetProductsByIdsOptions.getProductIdsFromCall(call);
    }

    @Nullable
    public String getProductCategory() {
        return productCategory;
    }

    @NonNull
    public List<String> getProductIds() {
        return productIds;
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
    private static List<String> getProductIdsFromCall(@NonNull PluginCall call) throws Exception {
        JSArray productIdsArray = call.getArray("productIds");
        if (productIdsArray == null) {
            throw CustomExceptions.PRODUCT_IDS_MISSING;
        }
        List<String> productIds = new ArrayList<>();
        try {
            for (int i = 0; i < productIdsArray.length(); i++) {
                productIds.add(productIdsArray.getString(i));
            }
        } catch (JSONException e) {
            throw CustomExceptions.PRODUCT_IDS_MISSING;
        }
        if (productIds.isEmpty()) {
            throw CustomExceptions.PRODUCT_IDS_MISSING;
        }
        return productIds;
    }
}
