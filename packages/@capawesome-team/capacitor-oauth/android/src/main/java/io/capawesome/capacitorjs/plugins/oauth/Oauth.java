package io.capawesome.capacitorjs.plugins.oauth;

import android.content.Intent;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import io.capawesome.capacitorjs.plugins.oauth.classes.CustomExceptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.DecodeIdTokenOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.GetAccessTokenExpirationDateOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.IsAccessTokenAvailableOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.IsAccessTokenExpiredOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.IsRefreshTokenAvailableOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.LoginOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.LogoutOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.options.RefreshTokenOptions;
import io.capawesome.capacitorjs.plugins.oauth.classes.results.DecodeIdTokenResult;
import io.capawesome.capacitorjs.plugins.oauth.classes.results.GetAccessTokenExpirationDateResult;
import io.capawesome.capacitorjs.plugins.oauth.classes.results.IsAccessTokenAvailableResult;
import io.capawesome.capacitorjs.plugins.oauth.classes.results.IsAccessTokenExpiredResult;
import io.capawesome.capacitorjs.plugins.oauth.classes.results.IsRefreshTokenAvailableResult;
import io.capawesome.capacitorjs.plugins.oauth.classes.results.LoginResult;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.NonEmptyCallback;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.NonEmptyResultCallback;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import net.openid.appauth.AuthorizationException;
import net.openid.appauth.AuthorizationRequest;
import net.openid.appauth.AuthorizationResponse;
import net.openid.appauth.AuthorizationService;
import net.openid.appauth.AuthorizationServiceConfiguration;
import net.openid.appauth.EndSessionRequest;
import net.openid.appauth.EndSessionResponse;
import net.openid.appauth.GrantTypeValues;
import net.openid.appauth.ResponseTypeValues;
import net.openid.appauth.TokenRequest;
import net.openid.appauth.TokenResponse;
import org.json.JSONObject;

public class Oauth {

    @NonNull
    private final OauthPlugin plugin;

    public Oauth(@NonNull OauthPlugin plugin) {
        this.plugin = plugin;
    }

    public void buildLoginIntent(@NonNull LoginOptions options, @NonNull NonEmptyCallback<Intent> callback) {
        fetchServiceConfiguration(
            options.getIssuerUrl(),
            options.getAuthorizationEndpoint(),
            options.getTokenEndpoint(),
            null,
            (config, error) -> {
                if (error != null) {
                    callback.error(error);
                    return;
                }

                AuthorizationRequest.Builder requestBuilder = new AuthorizationRequest.Builder(
                    config,
                    options.getClientId(),
                    ResponseTypeValues.CODE,
                    Uri.parse(options.getRedirectUrl())
                );

                List<String> scopes = options.getScopes();
                if (scopes != null && !scopes.isEmpty()) {
                    requestBuilder.setScopes(scopes);
                }
                if (options.getLoginHint() != null) {
                    requestBuilder.setLoginHint(options.getLoginHint());
                }
                if (options.getPrompt() != null) {
                    requestBuilder.setPrompt(options.getPrompt());
                }
                List<String> uiLocales = options.getUiLocales();
                if (uiLocales != null && !uiLocales.isEmpty()) {
                    requestBuilder.setUiLocalesValues(uiLocales);
                }
                Map<String, String> additionalParameters = options.getAdditionalParameters();
                if (!additionalParameters.isEmpty()) {
                    requestBuilder.setAdditionalParameters(additionalParameters);
                }

                AuthorizationRequest request = requestBuilder.build();
                AuthorizationService authService = new AuthorizationService(plugin.getContext());
                Intent authIntent = authService.getAuthorizationRequestIntent(request);
                callback.success(authIntent);
            }
        );
    }

    public void handleLoginResult(@Nullable Intent data, @NonNull NonEmptyResultCallback<LoginResult> callback) {
        if (data == null) {
            callback.error(CustomExceptions.USER_CANCELED);
            return;
        }

        AuthorizationResponse response = AuthorizationResponse.fromIntent(data);
        AuthorizationException exception = AuthorizationException.fromIntent(data);

        if (exception != null) {
            if (
                exception.type == AuthorizationException.TYPE_GENERAL_ERROR &&
                exception.code == AuthorizationException.GeneralErrors.USER_CANCELED_AUTH_FLOW.code
            ) {
                callback.error(CustomExceptions.USER_CANCELED);
            } else {
                callback.error(new Exception(exception.getMessage()));
            }
            return;
        }

        if (response == null) {
            callback.error(CustomExceptions.USER_CANCELED);
            return;
        }

        AuthorizationService authService = new AuthorizationService(plugin.getContext());
        authService.performTokenRequest(response.createTokenExchangeRequest(), (tokenResponse, tokenException) -> {
            if (tokenException != null) {
                callback.error(new Exception(tokenException.getMessage()));
                return;
            }
            if (tokenResponse == null) {
                callback.error(new Exception("Token response is null."));
                return;
            }

            LoginResult result = createLoginResult(tokenResponse);
            callback.success(result);
        });
    }

    public void buildLogoutIntent(@NonNull LogoutOptions options, @NonNull NonEmptyCallback<Intent> callback) {
        fetchServiceConfiguration(options.getIssuerUrl(), null, null, options.getEndSessionEndpoint(), (config, error) -> {
            if (error != null) {
                callback.error(error);
                return;
            }

            EndSessionRequest.Builder requestBuilder = new EndSessionRequest.Builder(config);
            if (options.getIdToken() != null) {
                requestBuilder.setIdTokenHint(options.getIdToken());
            }
            if (options.getPostLogoutRedirectUrl() != null) {
                requestBuilder.setPostLogoutRedirectUri(Uri.parse(options.getPostLogoutRedirectUrl()));
            }
            Map<String, String> additionalParameters = options.getAdditionalParameters();
            if (!additionalParameters.isEmpty()) {
                requestBuilder.setAdditionalParameters(additionalParameters);
            }

            EndSessionRequest request = requestBuilder.build();
            AuthorizationService authService = new AuthorizationService(plugin.getContext());
            Intent endSessionIntent = authService.getEndSessionRequestIntent(request);
            callback.success(endSessionIntent);
        });
    }

    public void handleLogoutResult(@Nullable Intent data, @NonNull EmptyCallback callback) {
        if (data == null) {
            callback.error(CustomExceptions.USER_CANCELED);
            return;
        }

        EndSessionResponse response = EndSessionResponse.fromIntent(data);
        AuthorizationException exception = AuthorizationException.fromIntent(data);

        if (exception != null) {
            if (
                exception.type == AuthorizationException.TYPE_GENERAL_ERROR &&
                exception.code == AuthorizationException.GeneralErrors.USER_CANCELED_AUTH_FLOW.code
            ) {
                callback.error(CustomExceptions.USER_CANCELED);
            } else {
                callback.error(new Exception(exception.getMessage()));
            }
            return;
        }

        if (response == null) {
            callback.error(CustomExceptions.USER_CANCELED);
            return;
        }

        callback.success();
    }

    public void refreshToken(@NonNull RefreshTokenOptions options, @NonNull NonEmptyResultCallback<LoginResult> callback) {
        fetchServiceConfiguration(options.getIssuerUrl(), null, options.getTokenEndpoint(), null, (config, error) -> {
            if (error != null) {
                callback.error(error);
                return;
            }

            Map<String, String> additionalParameters = options.getAdditionalParameters();
            TokenRequest.Builder requestBuilder = new TokenRequest.Builder(config, options.getClientId())
                .setGrantType(GrantTypeValues.REFRESH_TOKEN)
                .setRefreshToken(options.getRefreshToken());
            if (!additionalParameters.isEmpty()) {
                requestBuilder.setAdditionalParameters(additionalParameters);
            }

            TokenRequest tokenRequest = requestBuilder.build();
            AuthorizationService authService = new AuthorizationService(plugin.getContext());
            authService.performTokenRequest(tokenRequest, (tokenResponse, tokenException) -> {
                if (tokenException != null) {
                    callback.error(new Exception(tokenException.getMessage()));
                    return;
                }
                if (tokenResponse == null) {
                    callback.error(new Exception("Token response is null."));
                    return;
                }

                LoginResult result = createLoginResult(tokenResponse);
                callback.success(result);
            });
        });
    }

    @NonNull
    public DecodeIdTokenResult decodeIdToken(@NonNull DecodeIdTokenOptions options) throws Exception {
        String token = options.getToken();
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            throw CustomExceptions.INVALID_ID_TOKEN;
        }
        int flags = android.util.Base64.URL_SAFE | android.util.Base64.NO_WRAP | android.util.Base64.NO_PADDING;
        String headerJson = new String(android.util.Base64.decode(parts[0], flags), "UTF-8");
        String payloadJson = new String(android.util.Base64.decode(parts[1], flags), "UTF-8");
        JSONObject header = new JSONObject(headerJson);
        JSONObject payload = new JSONObject(payloadJson);
        return new DecodeIdTokenResult(header, payload);
    }

    @NonNull
    public GetAccessTokenExpirationDateResult getAccessTokenExpirationDate(@NonNull GetAccessTokenExpirationDateOptions options) {
        long millis = options.getAccessTokenExpirationDate();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String date = sdf.format(new Date(millis));
        return new GetAccessTokenExpirationDateResult(date);
    }

    @NonNull
    public IsAccessTokenAvailableResult isAccessTokenAvailable(@NonNull IsAccessTokenAvailableOptions options) {
        String accessToken = options.getAccessToken();
        boolean isAvailable = accessToken != null && !accessToken.isEmpty();
        return new IsAccessTokenAvailableResult(isAvailable);
    }

    @NonNull
    public IsAccessTokenExpiredResult isAccessTokenExpired(@NonNull IsAccessTokenExpiredOptions options) {
        long expirationDate = options.getAccessTokenExpirationDate();
        boolean isExpired = System.currentTimeMillis() >= expirationDate;
        return new IsAccessTokenExpiredResult(isExpired);
    }

    @NonNull
    public IsRefreshTokenAvailableResult isRefreshTokenAvailable(@NonNull IsRefreshTokenAvailableOptions options) {
        String refreshToken = options.getRefreshToken();
        boolean isAvailable = refreshToken != null && !refreshToken.isEmpty();
        return new IsRefreshTokenAvailableResult(isAvailable);
    }

    @NonNull
    private LoginResult createLoginResult(@NonNull TokenResponse tokenResponse) {
        String accessToken = tokenResponse.accessToken != null ? tokenResponse.accessToken : "";
        Long expirationDate = tokenResponse.accessTokenExpirationTime;
        String idToken = tokenResponse.idToken;
        String refreshToken = tokenResponse.refreshToken;
        String scope = tokenResponse.scope;
        String tokenType = tokenResponse.tokenType;
        return new LoginResult(accessToken, expirationDate, idToken, refreshToken, scope, tokenType);
    }

    private void fetchServiceConfiguration(
        @Nullable String issuerUrl,
        @Nullable String authorizationEndpoint,
        @Nullable String tokenEndpoint,
        @Nullable String endSessionEndpoint,
        @NonNull ServiceConfigurationCallback callback
    ) {
        if (issuerUrl != null) {
            AuthorizationServiceConfiguration.fetchFromIssuer(Uri.parse(issuerUrl), (config, exception) -> {
                if (exception != null) {
                    callback.onResult(null, CustomExceptions.DISCOVERY_FAILED);
                    return;
                }
                callback.onResult(config, null);
            });
        } else {
            Uri authEndpointUri = authorizationEndpoint != null
                ? Uri.parse(authorizationEndpoint)
                : Uri.parse("https://placeholder.invalid/authorize");
            Uri tokenEndpointUri = tokenEndpoint != null ? Uri.parse(tokenEndpoint) : Uri.parse("https://placeholder.invalid/token");

            AuthorizationServiceConfiguration config;
            if (endSessionEndpoint != null) {
                config = new AuthorizationServiceConfiguration(authEndpointUri, tokenEndpointUri, null, Uri.parse(endSessionEndpoint));
            } else {
                config = new AuthorizationServiceConfiguration(authEndpointUri, tokenEndpointUri);
            }
            callback.onResult(config, null);
        }
    }

    private interface ServiceConfigurationCallback {
        void onResult(@Nullable AuthorizationServiceConfiguration config, @Nullable Exception error);
    }
}
