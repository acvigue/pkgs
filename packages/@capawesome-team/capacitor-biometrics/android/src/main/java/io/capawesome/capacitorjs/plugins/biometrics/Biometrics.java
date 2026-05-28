package io.capawesome.capacitorjs.plugins.biometrics;

import android.app.KeyguardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import com.getcapacitor.Logger;
import io.capawesome.capacitorjs.plugins.biometrics.classes.CustomExceptions;
import io.capawesome.capacitorjs.plugins.biometrics.classes.options.AuthenticateOptions;
import io.capawesome.capacitorjs.plugins.biometrics.classes.results.GetAuthenticationTypeResult;
import io.capawesome.capacitorjs.plugins.biometrics.classes.results.GetBiometricStrengthLevelResult;
import io.capawesome.capacitorjs.plugins.biometrics.classes.results.GetBiometricTypeResult;
import io.capawesome.capacitorjs.plugins.biometrics.classes.results.HasDeviceCredentialResult;
import io.capawesome.capacitorjs.plugins.biometrics.classes.results.IsAvailableResult;
import io.capawesome.capacitorjs.plugins.biometrics.classes.results.IsEnrolledResult;
import io.capawesome.capacitorjs.plugins.biometrics.enums.AuthenticationType;
import io.capawesome.capacitorjs.plugins.biometrics.enums.BiometricStrength;
import io.capawesome.capacitorjs.plugins.biometrics.enums.BiometricType;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.NonEmptyCallback;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.Result;
import java.util.concurrent.Executor;

public class Biometrics {

    @Nullable
    private BiometricPrompt biometricPrompt;

    @Nullable
    private AuthenticationType lastAuthenticationType;

    @NonNull
    private final BiometricsPlugin plugin;

    public Biometrics(@NonNull BiometricsPlugin plugin) {
        this.plugin = plugin;
    }

    public void authenticate(@NonNull AuthenticateOptions options, @NonNull EmptyCallback callback) throws Exception {
        biometricPrompt = new BiometricPrompt(
            plugin.getActivity(),
            getMainThreadExecutor(),
            new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                    lastAuthenticationType = AuthenticationType.fromResultType(result.getAuthenticationType());
                    callback.success();
                    biometricPrompt = null;
                }

                @Override
                public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                    switch (errorCode) {
                        case BiometricPrompt.ERROR_CANCELED:
                            callback.error(CustomExceptions.SYSTEM_CANCELED);
                            break;
                        case BiometricPrompt.ERROR_LOCKOUT:
                            callback.error(CustomExceptions.LOCKOUT);
                            break;
                        case BiometricPrompt.ERROR_NO_BIOMETRICS:
                            callback.error(CustomExceptions.NOT_ENROLLED);
                            break;
                        case BiometricPrompt.ERROR_TIMEOUT:
                            callback.error(CustomExceptions.TIMEOUT);
                            break;
                        case BiometricPrompt.ERROR_NEGATIVE_BUTTON:
                        case BiometricPrompt.ERROR_USER_CANCELED:
                            callback.error(CustomExceptions.USER_CANCELED);
                            break;
                        case BiometricPrompt.ERROR_HW_UNAVAILABLE:
                            callback.error(CustomExceptions.UNAVAILABLE);
                            break;
                        default:
                            Logger.debug(BiometricsPlugin.TAG, "Unknown error code: " + errorCode);
                            callback.error(new Exception(errString.toString()));
                    }

                    biometricPrompt = null;
                }

                @Override
                public void onAuthenticationFailed() {
                    // This method is called when the authentication fails,
                    // but the user has not yet canceled the operation.
                    // The user can still try again (e.g. providing a fingerprint).
                }
            }
        );

        boolean allowDeviceCredential = options.getAllowDeviceCredential();
        BiometricStrength biometricStrength = options.getAndroidBiometricStrength();
        int authenticators = getAllowedAuthenticators(allowDeviceCredential, biometricStrength);

        BiometricPrompt.PromptInfo.Builder promptInfoBuilder = new BiometricPrompt.PromptInfo.Builder()
            .setTitle(options.getTitle())
            .setSubtitle(options.getSubtitle())
            .setAllowedAuthenticators(authenticators);

        if (!allowDeviceCredential) {
            promptInfoBuilder.setNegativeButtonText(options.getCancelButtonText());
        }

        BiometricPrompt.PromptInfo promptInfo = promptInfoBuilder.build();
        // Run the authentication on the main thread
        plugin
            .getActivity()
            .runOnUiThread(() -> {
                try {
                    biometricPrompt.authenticate(promptInfo);
                } catch (Exception exception) {
                    callback.error(exception);
                }
            });
    }

    @RequiresApi(api = android.os.Build.VERSION_CODES.Q)
    public void cancelAuthentication(@NonNull EmptyCallback callback) {
        if (biometricPrompt == null) {
            callback.error(CustomExceptions.NOT_ACTIVE);
            return;
        }

        biometricPrompt.cancelAuthentication();
        callback.success();
        biometricPrompt = null;
    }

    @RequiresApi(api = Build.VERSION_CODES.R)
    public Intent createBiometricEnrollIntent() throws Exception {
        BiometricManager biometricManager = getBiometricsManager();
        switch (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                throw CustomExceptions.ENROLLMENT_EXISTS;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                final Intent enrollIntent = new Intent(Settings.ACTION_BIOMETRIC_ENROLL);
                enrollIntent.putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, BiometricManager.Authenticators.BIOMETRIC_WEAK);
                return enrollIntent;
            default:
                throw CustomExceptions.UNAVAILABLE;
        }
    }

    public void getAuthenticationType(@NonNull NonEmptyCallback<Result> callback) {
        if (lastAuthenticationType == null) {
            callback.error(CustomExceptions.NOT_AUTHENTICATED);
            return;
        }

        callback.success(new GetAuthenticationTypeResult(lastAuthenticationType));
    }

    public void getBiometricStrengthLevel(@NonNull NonEmptyCallback<Result> callback) {
        BiometricManager biometricManager = getBiometricsManager();

        try {
            int authenticator = BiometricManager.Authenticators.BIOMETRIC_STRONG;
            if (biometricManager.canAuthenticate(authenticator) == BiometricManager.BIOMETRIC_SUCCESS) {
                callback.success(new GetBiometricStrengthLevelResult(BiometricStrength.STRONG));
                return;
            }

            authenticator = BiometricManager.Authenticators.BIOMETRIC_WEAK;
            if (biometricManager.canAuthenticate(authenticator) == BiometricManager.BIOMETRIC_SUCCESS) {
                callback.success(new GetBiometricStrengthLevelResult(BiometricStrength.WEAK));
                return;
            }

            callback.error(CustomExceptions.UNAVAILABLE);
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void getBiometricType(@NonNull NonEmptyCallback<Result> callback) {
        PackageManager packageManager = plugin.getContext().getPackageManager();

        // Check for face authentication (highest priority)
        if (packageManager.hasSystemFeature(PackageManager.FEATURE_FACE)) {
            callback.success(new GetBiometricTypeResult(BiometricType.FACE));
            return;
        }

        // Check for iris authentication
        if (packageManager.hasSystemFeature(PackageManager.FEATURE_IRIS)) {
            callback.success(new GetBiometricTypeResult(BiometricType.IRIS));
            return;
        }

        // Check for fingerprint authentication
        if (packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)) {
            callback.success(new GetBiometricTypeResult(BiometricType.FINGERPRINT));
            return;
        }

        // No biometric authentication available
        callback.success(new GetBiometricTypeResult(BiometricType.NONE));
    }

    public void hasDeviceCredential(@NonNull NonEmptyCallback<Result> callback) throws Exception {
        BiometricManager biometricManager = getBiometricsManager();

        if (android.os.Build.VERSION.SDK_INT <= android.os.Build.VERSION_CODES.P) {
            KeyguardManager keyguardManager = plugin.getContext().getSystemService(KeyguardManager.class);
            if (keyguardManager != null && keyguardManager.isDeviceSecure()) {
                callback.success(new HasDeviceCredentialResult(true));
            } else {
                callback.success(new HasDeviceCredentialResult(false));
            }
        } else {
            if (biometricManager.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS) {
                callback.success(new HasDeviceCredentialResult(true));
            } else {
                callback.success(new HasDeviceCredentialResult(false));
            }
        }
    }

    public void isAvailable(@NonNull NonEmptyCallback<Result> callback) throws Exception {
        BiometricManager biometricManager = getBiometricsManager();

        int authenticators = getAllowedAuthenticators(false, BiometricStrength.WEAK);

        switch (biometricManager.canAuthenticate(authenticators)) {
            case BiometricManager.BIOMETRIC_SUCCESS:
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                callback.success(new IsAvailableResult(true));
                break;
            default:
                callback.success(new IsAvailableResult(false));
                break;
        }
    }

    public void isEnrolled(@NonNull NonEmptyCallback<Result> callback) throws Exception {
        BiometricManager biometricManager = getBiometricsManager();

        int authenticators = getAllowedAuthenticators(false, BiometricStrength.WEAK);

        switch (biometricManager.canAuthenticate(authenticators)) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                callback.success(new IsEnrolledResult(true));
                break;
            default:
                callback.success(new IsEnrolledResult(false));
                break;
        }
    }

    private BiometricManager getBiometricsManager() {
        return BiometricManager.from(plugin.getContext());
    }

    private int getAllowedAuthenticators(boolean allowDeviceCredential, BiometricStrength biometricStrength) throws Exception {
        int authenticators;

        if (allowDeviceCredential) {
            authenticators = BiometricManager.Authenticators.DEVICE_CREDENTIAL | biometricStrength.toInt();
        } else {
            authenticators = biometricStrength.toInt();
        }

        return authenticators;
    }

    private Executor getMainThreadExecutor() {
        return new MainThreadExecutor();
    }

    private static class MainThreadExecutor implements Executor {

        private final Handler handler = new Handler(Looper.getMainLooper());

        @Override
        public void execute(@NonNull Runnable runnable) {
            handler.post(runnable);
        }
    }
}
