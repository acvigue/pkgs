package io.capawesome.capacitorjs.plugins.oauth.classes.results;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.Result;
import org.json.JSONObject;

public class LoginResult implements Result {

    @NonNull
    private final String accessToken;

    @Nullable
    private final Long accessTokenExpirationDate;

    @Nullable
    private final String idToken;

    @Nullable
    private final String refreshToken;

    @Nullable
    private final String scope;

    @Nullable
    private final String tokenType;

    public LoginResult(
        @NonNull String accessToken,
        @Nullable Long accessTokenExpirationDate,
        @Nullable String idToken,
        @Nullable String refreshToken,
        @Nullable String scope,
        @Nullable String tokenType
    ) {
        this.accessToken = accessToken;
        this.accessTokenExpirationDate = accessTokenExpirationDate;
        this.idToken = idToken;
        this.refreshToken = refreshToken;
        this.scope = scope;
        this.tokenType = tokenType;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("accessToken", accessToken);
        if (accessTokenExpirationDate != null) {
            result.put("accessTokenExpirationDate", accessTokenExpirationDate);
        }
        if (idToken != null) {
            result.put("idToken", idToken);
        }
        if (refreshToken != null) {
            result.put("refreshToken", refreshToken);
        }
        if (scope != null) {
            result.put("scope", scope);
        }
        if (tokenType != null) {
            result.put("tokenType", tokenType);
        }
        return result;
    }
}
