package io.capawesome.capacitorjs.plugins.biometrics.enums;

import androidx.annotation.Nullable;
import androidx.biometric.BiometricManager;

public enum BiometricStrength {
    WEAK("WEAK"),
    STRONG("STRONG");

    private final String value;

    BiometricStrength(String value) {
        this.value = value;
    }

    @Nullable
    public static BiometricStrength fromString(String value) {
        for (BiometricStrength type : BiometricStrength.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        return null;
    }

    public int toInt() throws Exception {
        return switch (value) {
            case "STRONG" -> BiometricManager.Authenticators.BIOMETRIC_STRONG;
            case "WEAK" -> BiometricManager.Authenticators.BIOMETRIC_WEAK;
            default -> throw new Exception("Invalid biometric strength value: " + value);
        };
    }
}
