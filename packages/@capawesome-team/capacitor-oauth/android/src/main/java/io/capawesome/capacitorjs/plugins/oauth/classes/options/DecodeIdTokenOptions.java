package io.capawesome.capacitorjs.plugins.oauth.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.oauth.classes.CustomExceptions;

public class DecodeIdTokenOptions {

    @NonNull
    private final String token;

    public DecodeIdTokenOptions(@NonNull PluginCall call) throws Exception {
        this.token = DecodeIdTokenOptions.getTokenFromCall(call);
    }

    @NonNull
    public String getToken() {
        return token;
    }

    @NonNull
    private static String getTokenFromCall(@NonNull PluginCall call) throws Exception {
        String token = call.getString("token");
        if (token == null) {
            throw CustomExceptions.TOKEN_MISSING;
        }
        return token;
    }
}
