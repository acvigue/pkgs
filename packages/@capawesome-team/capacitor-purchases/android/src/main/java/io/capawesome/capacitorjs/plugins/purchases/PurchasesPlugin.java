package io.capawesome.capacitorjs.plugins.purchases;

import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import io.capawesome.capacitorjs.plugins.purchases.classes.CustomException;
import io.capawesome.capacitorjs.plugins.purchases.classes.options.FinishTransactionOptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.options.GetProductByIdOptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.options.GetProductsByIdsOptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.options.IsIntroOfferAvailableForProductOptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.options.PurchaseProductOptions;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.GetCurrentTransactionsResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.GetProductByIdResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.GetProductsByIdsResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.GetUnfinishedTransactionsResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.IsAvailableResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.IsIntroOfferAvailableForProductResult;
import io.capawesome.capacitorjs.plugins.purchases.classes.results.PurchaseProductResult;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.Result;

@CapacitorPlugin(name = "Purchases")
public class PurchasesPlugin extends Plugin {

    private static final String TAG = "PurchasesPlugin";
    private static final String ERROR_UNKNOWN_ERROR = "An unknown error occurred.";

    @Nullable
    private Purchases implementation;

    @Override
    public void load() {
        implementation = new Purchases(this);
    }

    @PluginMethod
    public void finishTransaction(PluginCall call) {
        try {
            FinishTransactionOptions options = new FinishTransactionOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.finishTransaction(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getAllTransactions(PluginCall call) {
        rejectCallAsUnimplemented(call);
    }

    @PluginMethod
    public void getCurrentTransactions(PluginCall call) {
        try {
            NonEmptyResultCallback<GetCurrentTransactionsResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull GetCurrentTransactionsResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.getCurrentTransactions(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getUnfinishedTransactions(PluginCall call) {
        try {
            NonEmptyResultCallback<GetUnfinishedTransactionsResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull GetUnfinishedTransactionsResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.getUnfinishedTransactions(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isAvailable(PluginCall call) {
        try {
            NonEmptyResultCallback<IsAvailableResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull IsAvailableResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.isAvailable(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getProductById(PluginCall call) {
        try {
            GetProductByIdOptions options = new GetProductByIdOptions(call);
            NonEmptyResultCallback<GetProductByIdResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull GetProductByIdResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.getProductById(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getProductsByIds(PluginCall call) {
        try {
            GetProductsByIdsOptions options = new GetProductsByIdsOptions(call);
            NonEmptyResultCallback<GetProductsByIdsResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull GetProductsByIdsResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.getProductsByIds(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isIntroOfferAvailableForProduct(PluginCall call) {
        try {
            IsIntroOfferAvailableForProductOptions options = new IsIntroOfferAvailableForProductOptions(call);
            NonEmptyResultCallback<IsIntroOfferAvailableForProductResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull IsIntroOfferAvailableForProductResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.isIntroOfferAvailableForProduct(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void purchaseProduct(PluginCall call) {
        try {
            PurchaseProductOptions options = new PurchaseProductOptions(call);
            NonEmptyResultCallback<PurchaseProductResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull PurchaseProductResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.purchaseProduct(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void syncTransactions(PluginCall call) {
        try {
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.syncTransactions(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    private void rejectCall(@NonNull PluginCall call, @NonNull Exception exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = ERROR_UNKNOWN_ERROR;
        }
        Log.e(TAG, message, exception);
        if (exception instanceof CustomException) {
            CustomException customException = (CustomException) exception;
            String code = customException.getCode();
            if (code != null) {
                call.reject(message, code);
            } else {
                call.reject(message);
            }
        } else {
            call.reject(message);
        }
    }

    private void rejectCallAsUnimplemented(@NonNull PluginCall call) {
        call.unimplemented("This method is not available on this platform.");
    }

    private void resolveCall(@NonNull PluginCall call) {
        call.resolve();
    }

    private void resolveCall(@NonNull PluginCall call, @Nullable Result result) {
        if (result == null) {
            call.resolve();
        } else {
            call.resolve(result.toJSObject());
        }
    }
}
