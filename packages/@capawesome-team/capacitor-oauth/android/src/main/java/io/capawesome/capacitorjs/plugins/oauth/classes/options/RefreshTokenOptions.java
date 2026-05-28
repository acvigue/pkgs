package io.capawesome.capacitorjs.plugins.oauth.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.oauth.classes.CustomExceptions;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class RefreshTokenOptions {

    @Nullable
    private final String issuerUrl;

    @Nullable
    private final String tokenEndpoint;

    @NonNull
    private final String clientId;

    @NonNull
    private final String refreshToken;

    @NonNull
    private final Map<String, String> additionalParameters;

    public RefreshTokenOptions(@NonNull PluginCall call) throws Exception {
        this.issuerUrl = call.getString("issuerUrl");
        this.tokenEndpoint = call.getString("tokenEndpoint");
        this.clientId = RefreshTokenOptions.getClientIdFromCall(call);
        this.refreshToken = RefreshTokenOptions.getRefreshTokenFromCall(call);
        this.additionalParameters = RefreshTokenOptions.getAdditionalParametersFromCall(call);

        if (this.issuerUrl == null && this.tokenEndpoint == null) {
            throw CustomExceptions.TOKEN_ENDPOINT_MISSING;
        }
    }

    @Nullable
    public String getIssuerUrl() {
        return issuerUrl;
    }

    @Nullable
    public String getTokenEndpoint() {
        return tokenEndpoint;
    }

    @NonNull
    public String getClientId() {
        return clientId;
    }

    @NonNull
    public String getRefreshToken() {
        return refreshToken;
    }

    @NonNull
    public Map<String, String> getAdditionalParameters() {
        return additionalParameters;
    }

    @NonNull
    private static String getClientIdFromCall(@NonNull PluginCall call) throws Exception {
        String clientId = call.getString("clientId");
        if (clientId == null) {
            throw CustomExceptions.CLIENT_ID_MISSING;
        }
        return clientId;
    }

    @NonNull
    private static String getRefreshTokenFromCall(@NonNull PluginCall call) throws Exception {
        String refreshToken = call.getString("refreshToken");
        if (refreshToken == null) {
            throw CustomExceptions.REFRESH_TOKEN_MISSING;
        }
        return refreshToken;
    }

    @NonNull
    private static Map<String, String> getAdditionalParametersFromCall(@NonNull PluginCall call) {
        Map<String, String> params = new HashMap<>();
        JSObject additionalParameters = call.getObject("additionalParameters");
        if (additionalParameters != null) {
            Iterator<String> keys = additionalParameters.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                String value = additionalParameters.optString(key);
                if (value != null) {
                    params.put(key, value);
                }
            }
        }
        return params;
    }
}
