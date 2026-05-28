package io.capawesome.capacitorjs.plugins.audiorecorder.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import java.util.Objects;

public class StartRecordingOptions {

    private final int bitRate;
    private final int sampleRate;

    @Nullable
    private final String uri;

    public StartRecordingOptions(@NonNull PluginCall call) {
        this.bitRate = StartRecordingOptions.getBitRateFromCall(call);
        this.sampleRate = StartRecordingOptions.getSampleRateFromCall(call);
        this.uri = call.getString("uri");
    }

    public int getBitRate() {
        return this.bitRate;
    }

    public int getSampleRate() {
        return this.sampleRate;
    }

    @Nullable
    public String getUri() {
        return this.uri;
    }

    private static int getBitRateFromCall(@NonNull PluginCall call) {
        return Objects.requireNonNull(call.getInt("bitRate", 192000));
    }

    private static int getSampleRateFromCall(@NonNull PluginCall call) {
        return Objects.requireNonNull(call.getInt("sampleRate", 44100));
    }
}
