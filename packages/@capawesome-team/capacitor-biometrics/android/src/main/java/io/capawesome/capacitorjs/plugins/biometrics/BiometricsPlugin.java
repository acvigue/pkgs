package io.capawesome.capacitorjs.plugins.biometrics;

import static android.app.Activity.RESULT_CANCELED;

import android.content.Intent;
import androidx.activity.result.ActivityResult;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import com.getcapacitor.Logger;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;
import io.capawesome.capacitorjs.plugins.biometrics.classes.CustomException;
import io.capawesome.capacitorjs.plugins.biometrics.classes.CustomExceptions;
import io.capawesome.capacitorjs.plugins.biometrics.classes.options.AuthenticateOptions;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.NonEmptyCallback;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.Result;

@CapacitorPlugin(name = "Biometrics")
public class BiometricsPlugin extends Plugin {

    public static String ERROR_UNKNOWN_ERROR = "An unknown error has occurred.";
    public static String ERROR_BIOMETRIC_STRENGTH_INVALID = "androidBiometricStrength is invalid.";
    public static String TAG = "BiometricsPlugin";

    private final Biometrics implementation = new Biometrics(this);

    @PluginMethod
    public void authenticate(PluginCall call) {
        try {
            AuthenticateOptions options = new AuthenticateOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.authenticate(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void cancelAuthentication(PluginCall call) {
        try {
            if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
                rejectCallAsUnavailable(call);
                return;
            }

            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.cancelAuthentication(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void enroll(PluginCall call) {
        try {
            if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.R) {
                rejectCallAsUnavailable(call);
                return;
            }

            Intent intent = implementation.createBiometricEnrollIntent();
            startActivityForResult(call, intent, "handleEnrollCallback");
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getAuthenticationType(PluginCall call) {
        NonEmptyCallback<Result> callback = new NonEmptyCallback<>() {
            @Override
            public void success(@NonNull Result result) {
                resolveCall(call, result.toJSObject());
            }

            @Override
            public void error(Exception exception) {
                rejectCall(call, exception);
            }
        };

        implementation.getAuthenticationType(callback);
    }

    @PluginMethod
    public void getBiometricStrengthLevel(PluginCall call) {
        NonEmptyCallback<Result> callback = new NonEmptyCallback<>() {
            @Override
            public void success(@NonNull Result result) {
                resolveCall(call, result.toJSObject());
            }

            @Override
            public void error(Exception exception) {
                rejectCall(call, exception);
            }
        };

        implementation.getBiometricStrengthLevel(callback);
    }

    @PluginMethod
    public void getBiometricType(PluginCall call) {
        NonEmptyCallback<Result> callback = new NonEmptyCallback<>() {
            @Override
            public void success(@NonNull Result result) {
                resolveCall(call, result.toJSObject());
            }

            @Override
            public void error(Exception exception) {
                rejectCall(call, exception);
            }
        };

        implementation.getBiometricType(callback);
    }

    @PluginMethod
    public void hasDeviceCredential(PluginCall call) {
        try {
            NonEmptyCallback<Result> callback = new NonEmptyCallback<>() {
                @Override
                public void success(@NonNull Result result) {
                    resolveCall(call, result.toJSObject());
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.hasDeviceCredential(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isAvailable(PluginCall call) {
        try {
            NonEmptyCallback<Result> callback = new NonEmptyCallback<>() {
                @Override
                public void success(@NonNull Result result) {
                    resolveCall(call, result.toJSObject());
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.isAvailable(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isEnrolled(PluginCall call) {
        try {
            NonEmptyCallback<Result> callback = new NonEmptyCallback<>() {
                @Override
                public void success(@NonNull Result result) {
                    resolveCall(call, result.toJSObject());
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.isEnrolled(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @ActivityCallback
    private void handleEnrollCallback(@Nullable PluginCall call, ActivityResult result) {
        if (call == null) {
            return;
        }

        if (result.getResultCode() == RESULT_CANCELED) {
            rejectCall(call, CustomExceptions.USER_CANCELED);
            return;
        }

        resolveCall(call, null);
    }

    private void resolveCall(@NonNull PluginCall call, @Nullable JSObject result) {
        if (result == null) {
            call.resolve();
        } else {
            call.resolve(result);
        }
    }

    private void rejectCall(@NonNull PluginCall call, @NonNull Exception exception) {
        String code = null;
        if (exception instanceof CustomException) {
            code = ((CustomException) exception).getCode();
        }
        String message = exception.getMessage();
        if (message == null) {
            message = ERROR_UNKNOWN_ERROR;
        }
        Logger.error(TAG, message, exception);
        call.reject(message, code);
    }

    private void rejectCallAsUnavailable(@NonNull PluginCall call) {
        rejectCall(call, CustomExceptions.UNAVAILABLE);
    }
}
