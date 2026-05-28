package io.capawesome.capacitorjs.plugins.purchases.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.purchases.classes.CustomExceptions;

public class FinishTransactionOptions {

    @NonNull
    private final String transactionId;

    public FinishTransactionOptions(@NonNull PluginCall call) throws Exception {
        this.transactionId = FinishTransactionOptions.getTransactionIdFromCall(call);
    }

    @NonNull
    public String getTransactionId() {
        return transactionId;
    }

    @NonNull
    private static String getTransactionIdFromCall(@NonNull PluginCall call) throws Exception {
        String transactionId = call.getString("transactionId");
        if (transactionId == null) {
            throw CustomExceptions.TRANSACTION_ID_MISSING;
        }
        return transactionId;
    }
}
