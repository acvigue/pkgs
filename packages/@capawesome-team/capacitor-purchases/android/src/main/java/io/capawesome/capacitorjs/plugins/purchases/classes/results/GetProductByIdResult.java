package io.capawesome.capacitorjs.plugins.purchases.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.Result;

public class GetProductByIdResult implements Result {

    @NonNull
    private final Product product;

    public GetProductByIdResult(@NonNull Product product) {
        this.product = product;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("product", product.toJSObject());
        return result;
    }
}
