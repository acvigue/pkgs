package io.capawesome.capacitorjs.plugins.securepreferences.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.securepreferences.SecurePreferencesPlugin;

public class SetOptions {

    @NonNull
    private final String key;

    @NonNull
    private final String value;

    public SetOptions(@NonNull PluginCall call) throws Exception {
        this.key = SetOptions.getKeyFromCall(call);
        this.value = SetOptions.getValueFromCall(call);
    }

    @NonNull
    public String getKey() {
        return key;
    }

    @NonNull
    public String getValue() {
        return value;
    }

    @NonNull
    private static String getKeyFromCall(@NonNull PluginCall call) throws Exception {
        String key = call.getString("key");
        if (key == null) {
            throw new Exception(SecurePreferencesPlugin.ERROR_KEY_MISSING);
        }
        return key;
    }

    @NonNull
    private static String getValueFromCall(@NonNull PluginCall call) throws Exception {
        String value = call.getString("value");
        if (value == null) {
            throw new Exception(SecurePreferencesPlugin.ERROR_VALUE_MISSING);
        }
        return value;
    }
}
