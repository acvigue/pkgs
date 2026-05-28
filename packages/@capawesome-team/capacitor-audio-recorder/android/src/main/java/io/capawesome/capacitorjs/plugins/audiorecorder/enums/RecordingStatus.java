package io.capawesome.capacitorjs.plugins.audiorecorder.enums;

import androidx.annotation.NonNull;

public enum RecordingStatus {
    INACTIVE("INACTIVE"),
    RECORDING("RECORDING"),
    PAUSED("PAUSED");

    private final String value;

    private RecordingStatus(String value) {
        this.value = value;
    }

    @NonNull
    public String toString() {
        return value;
    }
}
