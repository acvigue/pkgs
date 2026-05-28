package io.capawesome.capacitorjs.plugins.sqlite;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Logger;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.BeginTransactionOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.ChangeEncryptionKeyOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.CloseOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.CommitTransactionOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.ExecuteOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.InitializeOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.OpenOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.QueryOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.RollbackTransactionOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.VacuumOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.results.ExecuteResult;
import io.capawesome.capacitorjs.plugins.sqlite.classes.results.GetVersionResult;
import io.capawesome.capacitorjs.plugins.sqlite.classes.results.OpenResult;
import io.capawesome.capacitorjs.plugins.sqlite.classes.results.QueryResult;
import io.capawesome.capacitorjs.plugins.sqlite.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.sqlite.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.sqlite.interfaces.Result;

@CapacitorPlugin(name = "Sqlite")
public class SqlitePlugin extends Plugin {

    public static final String TAG = "SqlitePlugin";
    public static final String ERROR_UNKNOWN_ERROR = "An unknown error occurred.";

    private Sqlite implementation;

    @Override
    public void load() {
        implementation = new Sqlite(this);
    }

    @PluginMethod
    public void beginTransaction(PluginCall call) {
        try {
            BeginTransactionOptions options = new BeginTransactionOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.beginTransaction(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void changeEncryptionKey(PluginCall call) {
        try {
            ChangeEncryptionKeyOptions options = new ChangeEncryptionKeyOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.changeEncryptionKey(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void close(PluginCall call) {
        try {
            CloseOptions options = new CloseOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.close(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void commitTransaction(PluginCall call) {
        try {
            CommitTransactionOptions options = new CommitTransactionOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.commitTransaction(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void execute(PluginCall call) {
        try {
            ExecuteOptions options = new ExecuteOptions(call);
            NonEmptyResultCallback<ExecuteResult> callback = new NonEmptyResultCallback<ExecuteResult>() {
                @Override
                public void success(@NonNull ExecuteResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.execute(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getVersion(PluginCall call) {
        try {
            NonEmptyResultCallback<GetVersionResult> callback = new NonEmptyResultCallback<GetVersionResult>() {
                @Override
                public void success(@NonNull GetVersionResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.getVersion(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void initialize(PluginCall call) {
        try {
            InitializeOptions options = new InitializeOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.initialize(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void open(PluginCall call) {
        try {
            OpenOptions options = new OpenOptions(call);
            NonEmptyResultCallback<OpenResult> callback = new NonEmptyResultCallback<OpenResult>() {
                @Override
                public void success(@NonNull OpenResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.open(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void query(PluginCall call) {
        try {
            QueryOptions options = new QueryOptions(call);
            NonEmptyResultCallback<QueryResult> callback = new NonEmptyResultCallback<QueryResult>() {
                @Override
                public void success(@NonNull QueryResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.query(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void rollbackTransaction(PluginCall call) {
        try {
            RollbackTransactionOptions options = new RollbackTransactionOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.rollbackTransaction(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void vacuum(PluginCall call) {
        try {
            VacuumOptions options = new VacuumOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };

            assert implementation != null;
            implementation.vacuum(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    private void rejectCall(@NonNull PluginCall call, @NonNull Exception exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = ERROR_UNKNOWN_ERROR;
        }
        Logger.error(TAG, message, exception);
        call.reject(message);
    }

    private void rejectCallAsUnavailable(@NonNull PluginCall call) {
        call.unavailable("This method is not available on this platform.");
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
