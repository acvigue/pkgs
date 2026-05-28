package io.capawesome.capacitorjs.plugins.purchases.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.purchases.classes.Transaction;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.Result;
import java.util.List;

public class GetUnfinishedTransactionsResult implements Result {

    @NonNull
    private final List<Transaction> transactions;

    public GetUnfinishedTransactionsResult(@NonNull List<Transaction> transactions) {
        this.transactions = transactions;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        JSArray transactionsArray = new JSArray();
        for (Transaction transaction : transactions) {
            transactionsArray.put(transaction.toJSObject());
        }
        result.put("transactions", transactionsArray);
        return result;
    }
}
