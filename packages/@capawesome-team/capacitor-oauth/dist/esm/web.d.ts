import { WebPlugin } from '@capacitor/core';
import type { AuthorizeOptions, AuthorizeResult, DecodeIdTokenOptions, DecodeIdTokenResult, GetAccessTokenExpirationDateOptions, GetAccessTokenExpirationDateResult, HandleRedirectCallbackResult, IsAccessTokenAvailableOptions, IsAccessTokenAvailableResult, IsAccessTokenExpiredOptions, IsAccessTokenExpiredResult, IsRefreshTokenAvailableOptions, IsRefreshTokenAvailableResult, LoginOptions, LoginResult, LogoutOptions, OauthPlugin, RefreshTokenOptions, RefreshTokenResult } from './definitions';
export declare class OauthWeb extends WebPlugin implements OauthPlugin {
    authorize(options: AuthorizeOptions): Promise<AuthorizeResult>;
    decodeIdToken(options: DecodeIdTokenOptions): Promise<DecodeIdTokenResult>;
    getAccessTokenExpirationDate(options: GetAccessTokenExpirationDateOptions): Promise<GetAccessTokenExpirationDateResult>;
    handleRedirectCallback(): Promise<HandleRedirectCallbackResult>;
    isAccessTokenAvailable(options: IsAccessTokenAvailableOptions): Promise<IsAccessTokenAvailableResult>;
    isAccessTokenExpired(options: IsAccessTokenExpiredOptions): Promise<IsAccessTokenExpiredResult>;
    isRefreshTokenAvailable(options: IsRefreshTokenAvailableOptions): Promise<IsRefreshTokenAvailableResult>;
    login(options: LoginOptions): Promise<LoginResult>;
    logout(options: LogoutOptions): Promise<void>;
    refreshToken(options: RefreshTokenOptions): Promise<RefreshTokenResult>;
    private base64UrlDecode;
    private fetchDiscoveryDocument;
    private generateCodeVerifier;
    private generateCodeChallenge;
    private generateRandomString;
    private mapTokenResponse;
    private resolveAuthorizationEndpoint;
    private resolveEndSessionEndpoint;
    private resolveTokenEndpoint;
}
