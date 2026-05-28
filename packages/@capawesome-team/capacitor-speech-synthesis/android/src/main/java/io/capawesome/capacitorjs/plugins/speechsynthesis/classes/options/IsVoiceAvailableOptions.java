package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.speechsynthesis.SpeechSynthesisPlugin;

public class IsVoiceAvailableOptions {

    @NonNull
    private final String voiceId;

    public IsVoiceAvailableOptions(@NonNull PluginCall call) throws Exception {
        this.voiceId = getVoiceId(call);
    }

    @NonNull
    public String getVoiceId() {
        return this.voiceId;
    }

    @NonNull
    private String getVoiceId(@NonNull PluginCall call) throws Exception {
        String voiceId = call.getString("voiceId");
        if (voiceId == null) {
            throw new Exception(SpeechSynthesisPlugin.ERROR_VOICE_ID_MISSING);
        }
        return voiceId;
    }
}
