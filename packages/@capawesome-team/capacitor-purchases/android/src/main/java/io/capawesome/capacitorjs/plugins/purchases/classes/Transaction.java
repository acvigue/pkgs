package io.capawesome.capacitorjs.plugins.purchases.classes;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.android.billingclient.api.Purchase;
import com.getcapacitor.JSObject;
import org.json.JSONObject;

public class Transaction {

    @NonNull
    private final String id;

    @Nullable
    private final String token;

    @Nullable
    private final String originalJson;

    @Nullable
    private final String productId;

    @Nullable
    private final String signature;

    public Transaction(@NonNull Purchase purchase) {
        this.id = purchase.getOrderId() != null ? purchase.getOrderId() : "";
        this.token = purchase.getPurchaseToken();
        this.productId = purchase.getProducts().isEmpty() ? null : purchase.getProducts().get(0);
        this.originalJson = purchase.getOriginalJson();
        this.signature = purchase.getSignature();
    }

    @NonNull
    public String getId() {
        return id;
    }

    @Nullable
    public String getToken() {
        return token;
    }

    @Nullable
    public String getProductId() {
        return productId;
    }

    @Nullable
    public String getOriginalJson() {
        return originalJson;
    }

    @Nullable
    public String getSignature() {
        return signature;
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("id", id);
        result.put("token", token);
        result.put("productId", productId);
        result.put("originalJson", originalJson);
        result.put("signature", signature);
        return result;
    }
}
