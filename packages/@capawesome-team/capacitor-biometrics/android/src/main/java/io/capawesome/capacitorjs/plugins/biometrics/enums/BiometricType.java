package io.capawesome.capacitorjs.plugins.biometrics.enums;

import androidx.annotation.NonNull;

public enum BiometricType {
    FACE("FACE"),
    FINGERPRINT("FINGERPRINT"),
    IRIS("IRIS"),
    NONE("NONE");

    private final String value;

    BiometricType(String value) {
        this.value = value;
    }

    @NonNull
    public String toString() {
        return value;
    }
}
