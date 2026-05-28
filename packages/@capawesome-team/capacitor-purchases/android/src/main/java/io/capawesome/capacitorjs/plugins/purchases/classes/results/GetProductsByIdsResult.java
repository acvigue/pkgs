package io.capawesome.capacitorjs.plugins.purchases.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.Result;
import java.util.List;

public class GetProductsByIdsResult implements Result {

    @NonNull
    private final List<Product> products;

    public GetProductsByIdsResult(@NonNull List<Product> products) {
        this.products = products;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSArray productsArray = new JSArray();
        for (Product product : products) {
            productsArray.put(product.toJSObject());
        }
        JSObject result = new JSObject();
        result.put("products", productsArray);
        return result;
    }
}
