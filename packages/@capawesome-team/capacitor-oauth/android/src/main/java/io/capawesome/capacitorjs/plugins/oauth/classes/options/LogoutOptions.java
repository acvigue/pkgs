package io.capawesome.capacitorjs.plugins.oauth.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.oauth.classes.CustomExceptions;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class LogoutOptions {

    @Nullable
    private final String issuerUrl;

    @Nullable
    private final String endSessionEndpoint;

    @Nullable
    private final String idToken;

    @Nullable
    private final String postLogoutRedirectUrl;

    @NonNull
    private final Map<String, String> additionalParameters;

    public LogoutOptions(@NonNull PluginCall call) throws Exception {
        this.issuerUrl = call.getString("issuerUrl");
        this.endSessionEndpoint = call.getString("endSessionEndpoint");
        this.idToken = call.getString("idToken");
        this.postLogoutRedirectUrl = call.getString("postLogoutRedirectUrl");
        this.additionalParameters = LogoutOptions.getAdditionalParametersFromCall(call);

        if (this.issuerUrl == null && this.endSessionEndpoint == null) {
            throw CustomExceptions.END_SESSION_ENDPOINT_MISSING;
        }
    }

    @Nullable
    public String getIssuerUrl() {
        return issuerUrl;
    }

    @Nullable
    public String getEndSessionEndpoint() {
        return endSessionEndpoint;
    }

    @Nullable
    public String getIdToken() {
        return idToken;
    }

    @Nullable
    public String getPostLogoutRedirectUrl() {
        return postLogoutRedirectUrl;
    }

    @NonNull
    public Map<String, String> getAdditionalParameters() {
        return additionalParameters;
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
