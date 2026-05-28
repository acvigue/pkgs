package io.capawesome.capacitorjs.plugins.speechrecognition.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;

public class DownloadOnDeviceLanguageOptions {

    @NonNull
    private final String language;

    public DownloadOnDeviceLanguageOptions(@NonNull PluginCall call) throws Exception {
        String language = call.getString("language");
        if (language == null) {
            throw new Exception("language must be provided.");
        }
        this.language = language;
    }

    @NonNull
    public String getLanguage() {
        return language;
    }
}
