package io.capawesome.capacitorjs.plugins.biometrics.classes.options;

import static io.capawesome.capacitorjs.plugins.biometrics.BiometricsPlugin.ERROR_BIOMETRIC_STRENGTH_INVALID;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.biometrics.enums.BiometricStrength;
import java.util.Objects;

public class AuthenticateOptions {

    @NonNull
    private final Boolean allowDeviceCredential;

    @NonNull
    private final BiometricStrength androidBiometricStrength;

    @NonNull
    private final String cancelButtonText;

    @NonNull
    private final String subtitle;

    @NonNull
    private final String title;

    public AuthenticateOptions(@NonNull PluginCall call) throws Exception {
        this.allowDeviceCredential = AuthenticateOptions.getAllowDeviceCredentialFromCall(call);
        this.androidBiometricStrength = AuthenticateOptions.getAndroidBiometricStrengthFromCall(call);
        this.cancelButtonText = AuthenticateOptions.getCancelButtonTextFromCall(call);
        this.subtitle = AuthenticateOptions.getSubtitleFromCall(call);
        this.title = AuthenticateOptions.getTitleFromCall(call);
    }

    @NonNull
    public Boolean getAllowDeviceCredential() {
        return allowDeviceCredential;
    }

    @NonNull
    public BiometricStrength getAndroidBiometricStrength() {
        return androidBiometricStrength;
    }

    @NonNull
    public String getCancelButtonText() {
        return cancelButtonText;
    }

    @NonNull
    public String getSubtitle() {
        return subtitle;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    @NonNull
    private static Boolean getAllowDeviceCredentialFromCall(@NonNull PluginCall call) {
        return Objects.requireNonNullElse(call.getBoolean("allowDeviceCredential"), false);
    }

    private static BiometricStrength getAndroidBiometricStrengthFromCall(@NonNull PluginCall call) throws Exception {
        String strengthAsString = Objects.requireNonNullElse(call.getString("androidBiometricStrength"), BiometricStrength.WEAK.toString());
        BiometricStrength strength = BiometricStrength.fromString(strengthAsString);
        if (strength == null) {
            throw new Exception(ERROR_BIOMETRIC_STRENGTH_INVALID);
        }
        return strength;
    }

    @NonNull
    private static String getCancelButtonTextFromCall(@NonNull PluginCall call) {
        return Objects.requireNonNullElse(call.getString("cancelButtonText"), "Cancel");
    }

    @NonNull
    private static String getSubtitleFromCall(@NonNull PluginCall call) {
        return Objects.requireNonNullElse(call.getString("subtitle"), "Please authenticate using your biometrics");
    }

    @NonNull
    private static String getTitleFromCall(@NonNull PluginCall call) {
        return Objects.requireNonNullElse(call.getString("title"), "Authentication required");
    }
}
