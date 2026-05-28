package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.speechsynthesis.SpeechSynthesisPlugin;

public class IsLanguageAvailableOptions {

    @NonNull
    private final String language;

    public IsLanguageAvailableOptions(@NonNull PluginCall call) throws Exception {
        this.language = getLanguage(call);
    }

    @NonNull
    public String getLanguage() {
        return language;
    }

    @NonNull
    private String getLanguage(@NonNull PluginCall call) throws Exception {
        String language = call.getString("language", null);
        if (language == null) {
            throw new Exception(SpeechSynthesisPlugin.ERROR_LANGUAGE_MISSING);
        }
        return language;
    }
}
