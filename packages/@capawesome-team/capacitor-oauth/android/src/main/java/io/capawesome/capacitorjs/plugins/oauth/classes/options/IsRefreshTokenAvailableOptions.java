package io.capawesome.capacitorjs.plugins.oauth.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;

public class IsRefreshTokenAvailableOptions {

    @Nullable
    private final String refreshToken;

    public IsRefreshTokenAvailableOptions(@NonNull PluginCall call) {
        this.refreshToken = call.getString("refreshToken");
    }

    @Nullable
    public String getRefreshToken() {
        return refreshToken;
    }
}
