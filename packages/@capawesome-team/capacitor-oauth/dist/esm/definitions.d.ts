/**
 * @since 0.1.0
 */
export interface OauthPlugin {
    /**
     * Decode a JWT ID token without verification.
     *
     * @since 0.1.0
     */
    decodeIdToken(options: DecodeIdTokenOptions): Promise<DecodeIdTokenResult>;
    /**
     * Get the access token expiration date as an ISO 8601 string.
     *
     * @since 0.1.0
     */
    getAccessTokenExpirationDate(options: GetAccessTokenExpirationDateOptions): Promise<GetAccessTokenExpirationDateResult>;
    /**
     * Check if an access token is available (non-null and non-empty).
     *
     * @since 0.1.0
     */
    isAccessTokenAvailable(options: IsAccessTokenAvailableOptions): Promise<IsAccessTokenAvailableResult>;
    /**
     * Check if the access token has expired.
     *
     * @since 0.1.0
     */
    isAccessTokenExpired(options: IsAccessTokenExpiredOptions): Promise<IsAccessTokenExpiredResult>;
    /**
     * Check if a refresh token is available (non-null and non-empty).
     *
     * @since 0.1.0
     */
    isRefreshTokenAvailable(options: IsRefreshTokenAvailableOptions): Promise<IsRefreshTokenAvailableResult>;
    /**
     * Handle the redirect callback after a login or logout redirect on the web.
     *
     * Call this method on page load when the URL contains authorization response parameters.
     *
     * Only available on Web.
     *
     * @since 0.1.0
     */
    handleRedirectCallback(): Promise<HandleRedirectCallbackResult>;
    /**
     * Start an OAuth 2.0 authorization code flow with PKCE.
     *
     * @since 0.1.0
     */
    login(options: LoginOptions): Promise<LoginResult>;
    /**
     * End the OAuth session by calling the end-session endpoint.
     *
     * Note that some providers (e.g. Microsoft Entra ID) may not redirect back to the app
     * after logout and instead show a "You have signed out" page. In this case, the user
     * has to close the browser manually which results in a `USER_CANCELED` error even though
     * the logout was successful.
     *
     * @since 0.1.0
     */
    logout(options: LogoutOptions): Promise<void>;
    /**
     * Refresh the access token using a refresh token.
     *
     * @since 0.1.0
     */
    refreshToken(options: RefreshTokenOptions): Promise<RefreshTokenResult>;
}
/**
 * @since 0.1.0
 */
export interface LoginOptions {
    /**
     * Additional parameters to include in the authorization request.
     *
     * @since 0.1.0
     * @example { audience: "https://my-api.example.com" }
     */
    additionalParameters?: Record<string, string>;
    /**
     * The authorization endpoint URL.
     *
     * Either `issuerUrl` or both `authorizationEndpoint` and `tokenEndpoint` must be provided.
     *
     * @since 0.1.0
     */
    authorizationEndpoint?: string;
    /**
     * The OAuth client ID.
     *
     * @since 0.1.0
     */
    clientId: string;
    /**
     * The OpenID Connect issuer URL for auto-discovery.
     *
     * The plugin will fetch the OpenID Connect discovery document from `{issuerUrl}/.well-known/openid-configuration`
     * to obtain the authorization and token endpoint URLs.
     *
     * Either `issuerUrl` or both `authorizationEndpoint` and `tokenEndpoint` must be provided.
     *
     * @since 0.1.0
     * @example "https://accounts.google.com"
     */
    issuerUrl?: string;
    /**
     * A hint to the authorization server about the user's identifier
     * to pre-fill the login form.
     *
     * @since 0.1.0
     * @example "user@example.com"
     */
    loginHint?: string;
    /**
     * Whether the authentication session should use an ephemeral web browser session.
     *
     * If `true`, the session will not share cookies or other browsing data with the user's
     * regular browser session. As a side effect, the system consent dialog
     * (e.g. "...wants to use 'example.com' to Sign In") is not shown.
     *
     * Only available on iOS.
     *
     * @since 0.1.5
     * @default false
     */
    prefersEphemeralWebBrowserSession?: boolean;
    /**
     * The prompt parameter to control the authorization server UI behavior.
     *
     * @since 0.1.0
     * @example "consent"
     */
    prompt?: string;
    /**
     * The redirect URI to use after authentication.
     *
     * @since 0.1.0
     * @example "com.example.app://oauth/callback"
     */
    redirectUrl: string;
    /**
     * The OAuth scopes to request.
     *
     * @since 0.1.0
     * @example ["openid", "profile"]
     */
    scopes?: string[];
    /**
     * The token endpoint URL.
     *
     * Either `issuerUrl` or both `authorizationEndpoint` and `tokenEndpoint` must be provided.
     *
     * @since 0.1.0
     */
    tokenEndpoint?: string;
    /**
     * The end-user's preferred languages for the authorization server UI,
     * as an ordered list of BCP47 language tags.
     *
     * @since 0.1.4
     * @example ["fr-CA", "fr", "en"]
     */
    uiLocales?: string[];
}
/**
 * @since 0.1.0
 */
export interface LoginResult {
    /**
     * The access token.
     *
     * @since 0.1.0
     */
    accessToken: string;
    /**
     * The access token expiration date in epoch milliseconds.
     *
     * @since 0.1.0
     */
    accessTokenExpirationDate?: number;
    /**
     * The JWT ID token (OpenID Connect).
     *
     * @since 0.1.0
     */
    idToken?: string;
    /**
     * The refresh token.
     *
     * @since 0.1.0
     */
    refreshToken?: string;
    /**
     * The granted scopes as a space-delimited string.
     *
     * @since 0.1.0
     */
    scope?: string;
    /**
     * The token type.
     *
     * @since 0.1.0
     * @example "Bearer"
     */
    tokenType?: string;
}
/**
 * @since 0.1.0
 */
export interface LogoutOptions {
    /**
     * Additional parameters to include in the end-session request.
     *
     * @since 0.1.0
     * @example { audience: "https://my-api.example.com" }
     */
    additionalParameters?: Record<string, string>;
    /**
     * The end-session endpoint URL.
     *
     * Either `issuerUrl` or `endSessionEndpoint` must be provided.
     *
     * @since 0.1.0
     */
    endSessionEndpoint?: string;
    /**
     * The ID token hint for session identification.
     *
     * @since 0.1.0
     */
    idToken?: string;
    /**
     * The OpenID Connect issuer URL used to fetch the discovery document
     * at `{issuerUrl}/.well-known/openid-configuration`.
     *
     * Either `issuerUrl` or `endSessionEndpoint` must be provided.
     *
     * @since 0.1.0
     * @example "https://accounts.google.com"
     */
    issuerUrl?: string;
    /**
     * The redirect URI to use after logout.
     *
     * @since 0.1.0
     */
    postLogoutRedirectUrl?: string;
    /**
     * Whether the authentication session should use an ephemeral web browser session.
     *
     * If `true`, the session will not share cookies or other browsing data with the user's
     * regular browser session. As a side effect, the system consent dialog
     * (e.g. "...wants to use 'example.com' to Sign Out") is not shown.
     *
     * Only available on iOS.
     *
     * @since 0.1.5
     * @default false
     */
    prefersEphemeralWebBrowserSession?: boolean;
}
/**
 * @since 0.1.0
 */
export interface RefreshTokenOptions {
    /**
     * The OpenID Connect issuer URL used to fetch the discovery document
     * at `{issuerUrl}/.well-known/openid-configuration`.
     *
     * Either `issuerUrl` or `tokenEndpoint` must be provided.
     *
     * @since 0.1.0
     * @example "https://accounts.google.com"
     */
    issuerUrl?: string;
    /**
     * The token endpoint URL.
     *
     * Either `issuerUrl` or `tokenEndpoint` must be provided.
     *
     * @since 0.1.0
     */
    tokenEndpoint?: string;
    /**
     * The OAuth client ID.
     *
     * @since 0.1.0
     */
    clientId: string;
    /**
     * The refresh token obtained from login.
     *
     * @since 0.1.0
     */
    refreshToken: string;
    /**
     * Additional parameters to include in the token refresh request.
     *
     * @since 0.1.0
     * @example { audience: "https://my-api.example.com" }
     */
    additionalParameters?: Record<string, string>;
}
/**
 * @since 0.1.0
 */
export type RefreshTokenResult = LoginResult;
/**
 * @since 0.1.0
 */
export type HandleRedirectCallbackResult = LoginResult;
/**
 * @since 0.1.0
 */
export interface DecodeIdTokenOptions {
    /**
     * The JWT ID token string to decode.
     *
     * @since 0.1.0
     */
    token: string;
}
/**
 * @since 0.1.0
 */
export interface DecodeIdTokenResult {
    /**
     * The decoded JWT header.
     *
     * @since 0.1.0
     * @example { alg: "RS256", typ: "JWT" }
     */
    header: Record<string, unknown>;
    /**
     * The decoded JWT payload containing the claims.
     *
     * @since 0.1.0
     * @example { sub: "1234567890", name: "John Doe", email: "john.doe@example.tld" }
     */
    payload: Record<string, unknown>;
}
/**
 * @since 0.1.0
 */
export interface GetAccessTokenExpirationDateOptions {
    /**
     * The access token expiration date in epoch milliseconds.
     *
     * @since 0.1.0
     */
    accessTokenExpirationDate: number;
}
/**
 * @since 0.1.0
 */
export interface GetAccessTokenExpirationDateResult {
    /**
     * The access token expiration date as an ISO 8601 string.
     *
     * @since 0.1.0
     * @example "2025-12-31T23:59:59.000Z"
     */
    date: string;
}
/**
 * @since 0.1.0
 */
export interface IsAccessTokenAvailableOptions {
    /**
     * The access token to check.
     *
     * @since 0.1.0
     */
    accessToken?: string;
}
/**
 * @since 0.1.0
 */
export interface IsAccessTokenAvailableResult {
    /**
     * Whether the access token is non-null and non-empty.
     *
     * @since 0.1.0
     */
    isAvailable: boolean;
}
/**
 * @since 0.1.0
 */
export interface IsAccessTokenExpiredOptions {
    /**
     * The access token expiration date in epoch milliseconds.
     *
     * @since 0.1.0
     */
    accessTokenExpirationDate: number;
}
/**
 * @since 0.1.0
 */
export interface IsAccessTokenExpiredResult {
    /**
     * Whether the access token has expired.
     *
     * @since 0.1.0
     */
    isExpired: boolean;
}
/**
 * @since 0.1.0
 */
export interface IsRefreshTokenAvailableOptions {
    /**
     * The refresh token to check.
     *
     * @since 0.1.0
     */
    refreshToken?: string;
}
/**
 * @since 0.1.0
 */
export interface IsRefreshTokenAvailableResult {
    /**
     * Whether the refresh token is non-null and non-empty.
     *
     * @since 0.1.0
     */
    isAvailable: boolean;
}
/**
 * @since 0.1.0
 */
export declare enum ErrorCode {
    /**
     * The user canceled the OAuth flow.
     *
     * @since 0.1.0
     */
    UserCanceled = "USER_CANCELED",
    /**
     * Failed to fetch the OpenID Connect discovery document.
     *
     * @since 0.1.0
     */
    DiscoveryFailed = "DISCOVERY_FAILED",
    /**
     * The JWT ID token is malformed and could not be decoded.
     *
     * @since 0.1.0
     */
    InvalidIdToken = "INVALID_ID_TOKEN"
}
