package io.capawesome.capacitorjs.plugins.securepreferences.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.securepreferences.SecurePreferencesPlugin;

public class GetOptions {

    @NonNull
    private final String key;

    public GetOptions(@NonNull PluginCall call) throws Exception {
        this.key = GetOptions.getKeyFromCall(call);
    }

    @NonNull
    public String getKey() {
        return key;
    }

    @NonNull
    private static String getKeyFromCall(@NonNull PluginCall call) throws Exception {
        String key = call.getString("key");
        if (key == null) {
            throw new Exception(SecurePreferencesPlugin.ERROR_KEY_MISSING);
        }
        return key;
    }
}
