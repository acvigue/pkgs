package io.capawesome.capacitorjs.plugins.oauth;

import static android.app.Activity.RESULT_CANCELED;

import android.content.Intent;
import androidx.activity.result.ActivityResult;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Logger;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;
import io.capawesome.capacitorjs.plugins.oauth.classes.CustomException;
import io.capawesome.capacitorjs.plugins.oauth.classes.CustomExceptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.DecodeIdTokenOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.GetAccessTokenExpirationDateOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.IsAccessTokenAvailableOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.IsAccessTokenExpiredOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.IsRefreshTokenAvailableOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.LoginOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.LogoutOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.RefreshTokenOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.results.LoginResult;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.NonEmptyCallback;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.Result;

@CapacitorPlugin(name = "Oauth")
public class OauthPlugin extends Plugin {

    public static final String ERROR_UNKNOWN_ERROR = "An unknown error has occurred.";
    public static final String TAG = "OauthPlugin";

    private final Oauth implementation = new Oauth(this);

    @PluginMethod
    public void authorize(PluginCall call) {
        // Authorization-only flow (raw callback URL, no token exchange). Not yet
        // implemented on Android; use login() or implement via
        // AuthorizationService.getAuthorizationRequestIntent when needed.
        rejectCallAsUnimplemented(call);
    }

    @PluginMethod
    public void decodeIdToken(PluginCall call) {
        try {
            DecodeIdTokenOptions options = new DecodeIdTokenOptions(call);
            Result result = implementation.decodeIdToken(options);
            resolveCall(call, result);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getAccessTokenExpirationDate(PluginCall call) {
        try {
            GetAccessTokenExpirationDateOptions options = new GetAccessTokenExpirationDateOptions(call);
            Result result = implementation.getAccessTokenExpirationDate(options);
            resolveCall(call, result);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void handleRedirectCallback(PluginCall call) {
        rejectCallAsUnimplemented(call);
    }

    @PluginMethod
    public void isAccessTokenAvailable(PluginCall call) {
        try {
            IsAccessTokenAvailableOptions options = new IsAccessTokenAvailableOptions(call);
            Result result = implementation.isAccessTokenAvailable(options);
            resolveCall(call, result);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isAccessTokenExpired(PluginCall call) {
        try {
            IsAccessTokenExpiredOptions options = new IsAccessTokenExpiredOptions(call);
            Result result = implementation.isAccessTokenExpired(options);
            resolveCall(call, result);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isRefreshTokenAvailable(PluginCall call) {
        try {
            IsRefreshTokenAvailableOptions options = new IsRefreshTokenAvailableOptions(call);
            Result result = implementation.isRefreshTokenAvailable(options);
            resolveCall(call, result);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void login(PluginCall call) {
        try {
            LoginOptions options = new LoginOptions(call);
            NonEmptyCallback<Intent> callback = new NonEmptyCallback<>() {
                @Override
                public void success(@NonNull Intent intent) {
                    startActivityForResult(call, intent, "handleLoginActivityResult");
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.buildLoginIntent(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void logout(PluginCall call) {
        try {
            LogoutOptions options = new LogoutOptions(call);
            NonEmptyCallback<Intent> callback = new NonEmptyCallback<>() {
                @Override
                public void success(@NonNull Intent intent) {
                    startActivityForResult(call, intent, "handleLogoutActivityResult");
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.buildLogoutIntent(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void refreshToken(PluginCall call) {
        try {
            RefreshTokenOptions options = new RefreshTokenOptions(call);
            NonEmptyResultCallback<LoginResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull LoginResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.refreshToken(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @ActivityCallback
    private void handleLoginActivityResult(@Nullable PluginCall call, ActivityResult activityResult) {
        if (call == null) {
            return;
        }

        if (activityResult.getResultCode() == RESULT_CANCELED && activityResult.getData() == null) {
            rejectCall(call, CustomExceptions.USER_CANCELED);
            return;
        }

        NonEmptyResultCallback<LoginResult> callback = new NonEmptyResultCallback<>() {
            @Override
            public void success(@NonNull LoginResult result) {
                resolveCall(call, result);
            }

            @Override
            public void error(Exception exception) {
                rejectCall(call, exception);
            }
        };

        implementation.handleLoginResult(activityResult.getData(), callback);
    }

    @ActivityCallback
    private void handleLogoutActivityResult(@Nullable PluginCall call, ActivityResult activityResult) {
        if (call == null) {
            return;
        }

        if (activityResult.getResultCode() == RESULT_CANCELED && activityResult.getData() == null) {
            rejectCall(call, CustomExceptions.USER_CANCELED);
            return;
        }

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

        implementation.handleLogoutResult(activityResult.getData(), callback);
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

    private void rejectCallAsUnimplemented(@NonNull PluginCall call) {
        call.unimplemented("Not implemented on this platform.");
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
