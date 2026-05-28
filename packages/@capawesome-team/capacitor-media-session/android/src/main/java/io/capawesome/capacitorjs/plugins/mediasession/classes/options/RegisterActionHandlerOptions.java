package io.capawesome.capacitorjs.plugins.mediasession.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.mediasession.MediaSessionPlugin;

public class RegisterActionHandlerOptions {

    @NonNull
    private final String action;

    public RegisterActionHandlerOptions(@NonNull PluginCall call) throws Exception {
        this.action = getActionFromCall(call);
    }

    @NonNull
    public String getAction() {
        return action;
    }

    @NonNull
    private static String getActionFromCall(@NonNull PluginCall call) throws Exception {
        String action = call.getString("action");
        if (action == null) {
            throw new Exception(MediaSessionPlugin.ERROR_ACTION_MISSING);
        }
        return action;
    }
}
