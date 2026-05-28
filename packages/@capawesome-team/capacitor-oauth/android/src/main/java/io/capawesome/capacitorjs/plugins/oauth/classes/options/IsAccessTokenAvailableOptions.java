package io.capawesome.capacitorjs.plugins.oauth.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;

public class IsAccessTokenAvailableOptions {

    @Nullable
    private final String accessToken;

    public IsAccessTokenAvailableOptions(@NonNull PluginCall call) {
        this.accessToken = call.getString("accessToken");
    }

    @Nullable
    public String getAccessToken() {
        return accessToken;
    }
}
