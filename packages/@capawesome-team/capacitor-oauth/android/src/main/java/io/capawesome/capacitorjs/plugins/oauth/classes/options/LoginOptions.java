package io.capawesome.capacitorjs.plugins.oauth.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.oauth.classes.CustomExceptions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;

public class LoginOptions {

    @Nullable
    private final String issuerUrl;

    @Nullable
    private final String authorizationEndpoint;

    @Nullable
    private final String tokenEndpoint;

    @NonNull
    private final String clientId;

    @NonNull
    private final String redirectUrl;

    @Nullable
    private final List<String> scopes;

    @Nullable
    private final String loginHint;

    @Nullable
    private final String prompt;

    @Nullable
    private final List<String> uiLocales;

    @NonNull
    private final Map<String, String> additionalParameters;

    public LoginOptions(@NonNull PluginCall call) throws Exception {
        this.issuerUrl = call.getString("issuerUrl");
        this.authorizationEndpoint = call.getString("authorizationEndpoint");
        this.tokenEndpoint = call.getString("tokenEndpoint");
        this.clientId = LoginOptions.getClientIdFromCall(call);
        this.redirectUrl = LoginOptions.getRedirectUrlFromCall(call);
        this.scopes = LoginOptions.getScopesFromCall(call);
        this.loginHint = call.getString("loginHint");
        this.prompt = call.getString("prompt");
        this.uiLocales = LoginOptions.getUiLocalesFromCall(call);
        this.additionalParameters = LoginOptions.getAdditionalParametersFromCall(call);

        if (this.issuerUrl == null && (this.authorizationEndpoint == null || this.tokenEndpoint == null)) {
            throw CustomExceptions.AUTHORIZATION_ENDPOINT_MISSING;
        }
    }

    @Nullable
    public String getIssuerUrl() {
        return issuerUrl;
    }

    @Nullable
    public String getAuthorizationEndpoint() {
        return authorizationEndpoint;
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
    public String getRedirectUrl() {
        return redirectUrl;
    }

    @Nullable
    public List<String> getScopes() {
        return scopes;
    }

    @Nullable
    public String getLoginHint() {
        return loginHint;
    }

    @Nullable
    public String getPrompt() {
        return prompt;
    }

    @Nullable
    public List<String> getUiLocales() {
        return uiLocales;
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
    private static String getRedirectUrlFromCall(@NonNull PluginCall call) throws Exception {
        String redirectUrl = call.getString("redirectUrl");
        if (redirectUrl == null) {
            throw CustomExceptions.REDIRECT_URL_MISSING;
        }
        return redirectUrl;
    }

    @Nullable
    private static List<String> getScopesFromCall(@NonNull PluginCall call) {
        JSArray scopesArray = call.getArray("scopes");
        if (scopesArray == null) {
            return null;
        }
        try {
            List<String> scopes = new ArrayList<>();
            for (int i = 0; i < scopesArray.length(); i++) {
                scopes.add(scopesArray.getString(i));
            }
            return scopes;
        } catch (Exception e) {
            return null;
        }
    }

    @Nullable
    private static List<String> getUiLocalesFromCall(@NonNull PluginCall call) {
        JSArray uiLocalesArray = call.getArray("uiLocales");
        if (uiLocalesArray == null) {
            return null;
        }
        try {
            List<String> uiLocales = new ArrayList<>();
            for (int i = 0; i < uiLocalesArray.length(); i++) {
                uiLocales.add(uiLocalesArray.getString(i));
            }
            return uiLocales;
        } catch (Exception e) {
            return null;
        }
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
