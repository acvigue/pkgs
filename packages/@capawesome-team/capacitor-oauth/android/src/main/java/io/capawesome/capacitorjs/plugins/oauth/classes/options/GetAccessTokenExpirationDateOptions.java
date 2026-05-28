package io.capawesome.capacitorjs.plugins.oauth.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;

public class GetAccessTokenExpirationDateOptions {

    private final long accessTokenExpirationDate;

    public GetAccessTokenExpirationDateOptions(@NonNull PluginCall call) {
        this.accessTokenExpirationDate = GetAccessTokenExpirationDateOptions.getAccessTokenExpirationDateFromCall(call);
    }

    public long getAccessTokenExpirationDate() {
        return accessTokenExpirationDate;
    }

    private static long getAccessTokenExpirationDateFromCall(@NonNull PluginCall call) {
        Double value = call.getDouble("accessTokenExpirationDate");
        if (value == null) {
            return 0;
        }
        return value.longValue();
    }
}
