package io.capawesome.capacitorjs.plugins.audioplayer.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;

public class StopOptions {

    private final boolean deactivateAudioSession;

    public StopOptions(@NonNull PluginCall call) {
        Boolean value = call.getBoolean("deactivateAudioSession");
        this.deactivateAudioSession = value == null ? true : value;
    }

    public boolean getDeactivateAudioSession() {
        return deactivateAudioSession;
    }
}
