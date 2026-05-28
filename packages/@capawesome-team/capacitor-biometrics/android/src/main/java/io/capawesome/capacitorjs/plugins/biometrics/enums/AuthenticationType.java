package io.capawesome.capacitorjs.plugins.biometrics.enums;

import static androidx.biometric.BiometricPrompt.AUTHENTICATION_RESULT_TYPE_BIOMETRIC;
import static androidx.biometric.BiometricPrompt.AUTHENTICATION_RESULT_TYPE_DEVICE_CREDENTIAL;

import androidx.annotation.NonNull;

public enum AuthenticationType {
    BIOMETRIC("BIOMETRIC"),
    DEVICE_CREDENTIAL("DEVICE_CREDENTIAL"),
    UNKNOWN("UNKNOWN");

    private final String value;

    AuthenticationType(String value) {
        this.value = value;
    }

    @NonNull
    public String toString() {
        return value;
    }

    public static AuthenticationType fromResultType(int resultType) {
        return switch (resultType) {
            case AUTHENTICATION_RESULT_TYPE_BIOMETRIC -> BIOMETRIC;
            case AUTHENTICATION_RESULT_TYPE_DEVICE_CREDENTIAL -> DEVICE_CREDENTIAL;
            default -> UNKNOWN;
        };
    }
}
