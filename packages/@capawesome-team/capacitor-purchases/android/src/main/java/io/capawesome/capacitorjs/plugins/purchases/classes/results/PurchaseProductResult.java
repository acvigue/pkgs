package io.capawesome.capacitorjs.plugins.purchases.classes.results;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.purchases.classes.Transaction;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.Result;

public class PurchaseProductResult implements Result {

    @Nullable
    private final Transaction transaction;

    public PurchaseProductResult(@Nullable Transaction transaction) {
        this.transaction = transaction;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        if (transaction != null) {
            result.put("transaction", transaction.toJSObject());
        }
        return result;
    }
}
