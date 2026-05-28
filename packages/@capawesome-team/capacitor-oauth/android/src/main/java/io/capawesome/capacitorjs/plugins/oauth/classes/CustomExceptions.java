package io.capawesome.capacitorjs.plugins.oauth.classes;

public class CustomExceptions {

    public static final CustomException AUTHORIZATION_ENDPOINT_MISSING = new CustomException(
        null,
        "Either issuerUrl or authorizationEndpoint must be provided."
    );
    public static final CustomException CLIENT_ID_MISSING = new CustomException(null, "clientId must be provided.");
    public static final CustomException DISCOVERY_FAILED = new CustomException(
        "DISCOVERY_FAILED",
        "Failed to fetch the OpenID Connect discovery document."
    );
    public static final CustomException END_SESSION_ENDPOINT_MISSING = new CustomException(
        null,
        "Either issuerUrl or endSessionEndpoint must be provided."
    );
    public static final CustomException INVALID_ID_TOKEN = new CustomException(
        "INVALID_ID_TOKEN",
        "The JWT ID token is malformed and could not be decoded."
    );
    public static final CustomException REDIRECT_URL_MISSING = new CustomException(null, "redirectUrl must be provided.");
    public static final CustomException REFRESH_TOKEN_MISSING = new CustomException(null, "refreshToken must be provided.");
    public static final CustomException TOKEN_ENDPOINT_MISSING = new CustomException(
        null,
        "Either issuerUrl or tokenEndpoint must be provided."
    );
    public static final CustomException TOKEN_MISSING = new CustomException(null, "token must be provided.");
    public static final CustomException USER_CANCELED = new CustomException("USER_CANCELED", "User canceled the operation.");
}
