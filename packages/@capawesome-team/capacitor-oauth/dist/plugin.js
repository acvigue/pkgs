var capacitorOauth = (function (exports, core) {
    'use strict';

    /**
     * @since 0.1.0
     */
    exports.ErrorCode = void 0;
    (function (ErrorCode) {
        /**
         * The user canceled the OAuth flow.
         *
         * @since 0.1.0
         */
        ErrorCode["UserCanceled"] = "USER_CANCELED";
        /**
         * Failed to fetch the OpenID Connect discovery document.
         *
         * @since 0.1.0
         */
        ErrorCode["DiscoveryFailed"] = "DISCOVERY_FAILED";
        /**
         * The JWT ID token is malformed and could not be decoded.
         *
         * @since 0.1.0
         */
        ErrorCode["InvalidIdToken"] = "INVALID_ID_TOKEN";
    })(exports.ErrorCode || (exports.ErrorCode = {}));

    const Oauth = core.registerPlugin('Oauth', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.OauthWeb()),
    });

    const SESSION_STORAGE_KEY_CODE_VERIFIER = '__capawesome_oauth_code_verifier';
    const SESSION_STORAGE_KEY_LOGIN_OPTIONS = '__capawesome_oauth_login_options';
    const SESSION_STORAGE_KEY_STATE = '__capawesome_oauth_state';
    class OauthWeb extends core.WebPlugin {

        async authorize(options) {
            const redirectUrl = new URL(options.redirectUrl);
            // Must be opened synchronously so the browser attributes the popup to the
            // user gesture that triggered the plugin call.
            const popup = window.open('', 'oauth_authorize', 'width=500,height=700');
            if (!popup) {
                throw new core.CapacitorException('Failed to open the authorization popup. Please allow popups for this site.', undefined);
            }
            popup.location.href = options.url;
            return new Promise((resolve, reject) => {
                const timer = window.setInterval(() => {
                    if (popup.closed) {
                        window.clearInterval(timer);
                        reject(new core.CapacitorException('The user canceled the authorization flow.', undefined, { code: exports.ErrorCode.UserCanceled }));
                        return;
                    }
                    let href;
                    try {
                        // Throws while the popup is on the (cross-origin) authorization server.
                        href = popup.location.href;
                    }
                    catch (_a) {
                        return;
                    }
                    if (!href || href === 'about:blank' || popup.location.pathname !== redirectUrl.pathname) {
                        return;
                    }
                    window.clearInterval(timer);
                    popup.close();
                    resolve({ callbackUrl: href });
                }, 200);
            });
        }
        async decodeIdToken(options) {
            const { token } = options;
            const parts = token.split('.');
            if (parts.length < 2) {
                throw new core.CapacitorException('The JWT ID token is malformed and could not be decoded.', core.ExceptionCode.Unimplemented, { code: exports.ErrorCode.InvalidIdToken });
            }
            const header = JSON.parse(this.base64UrlDecode(parts[0]));
            const payload = JSON.parse(this.base64UrlDecode(parts[1]));
            return { header, payload };
        }
        async getAccessTokenExpirationDate(options) {
            const { accessTokenExpirationDate } = options;
            const date = new Date(accessTokenExpirationDate).toISOString();
            return { date };
        }
        async handleRedirectCallback() {
            const url = new URL(window.location.href);
            const code = url.searchParams.get('code');
            const state = url.searchParams.get('state');
            const error = url.searchParams.get('error');
            if (error) {
                const errorDescription = url.searchParams.get('error_description') || error;
                throw new core.CapacitorException(errorDescription, undefined, {
                    code: error,
                });
            }
            if (!code) {
                throw new core.CapacitorException('No authorization code found in the URL.', undefined);
            }
            const storedState = sessionStorage.getItem(SESSION_STORAGE_KEY_STATE);
            if (state !== storedState) {
                throw new core.CapacitorException('State mismatch. Possible CSRF attack.', undefined);
            }
            const codeVerifier = sessionStorage.getItem(SESSION_STORAGE_KEY_CODE_VERIFIER);
            const loginOptionsJson = sessionStorage.getItem(SESSION_STORAGE_KEY_LOGIN_OPTIONS);
            if (!codeVerifier || !loginOptionsJson) {
                throw new core.CapacitorException('No stored login state found. Call login() first.', undefined);
            }
            const loginOptions = JSON.parse(loginOptionsJson);
            const tokenEndpoint = await this.resolveTokenEndpoint(loginOptions.issuerUrl, loginOptions.tokenEndpoint);
            const body = new URLSearchParams({
                grant_type: 'authorization_code',
                code,
                redirect_uri: loginOptions.redirectUrl,
                client_id: loginOptions.clientId,
                code_verifier: codeVerifier,
            });
            const response = await fetch(tokenEndpoint, {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: body.toString(),
            });
            if (!response.ok) {
                const errorBody = await response.text();
                throw new core.CapacitorException(`Token exchange failed: ${errorBody}`, undefined);
            }
            const tokenResponse = await response.json();
            sessionStorage.removeItem(SESSION_STORAGE_KEY_CODE_VERIFIER);
            sessionStorage.removeItem(SESSION_STORAGE_KEY_LOGIN_OPTIONS);
            sessionStorage.removeItem(SESSION_STORAGE_KEY_STATE);
            // Clean up URL
            window.history.replaceState({}, document.title, window.location.pathname);
            return this.mapTokenResponse(tokenResponse);
        }
        async isAccessTokenAvailable(options) {
            const { accessToken } = options;
            const isAvailable = accessToken !== undefined &&
                accessToken !== null &&
                accessToken.length > 0;
            return { isAvailable };
        }
        async isAccessTokenExpired(options) {
            const { accessTokenExpirationDate } = options;
            const isExpired = Date.now() >= accessTokenExpirationDate;
            return { isExpired };
        }
        async isRefreshTokenAvailable(options) {
            const { refreshToken } = options;
            const isAvailable = refreshToken !== undefined &&
                refreshToken !== null &&
                refreshToken.length > 0;
            return { isAvailable };
        }
        async login(options) {
            const authorizationEndpoint = await this.resolveAuthorizationEndpoint(options.issuerUrl, options.authorizationEndpoint);
            const tokenEndpoint = await this.resolveTokenEndpoint(options.issuerUrl, options.tokenEndpoint);
            const codeVerifier = this.generateCodeVerifier();
            const codeChallenge = await this.generateCodeChallenge(codeVerifier);
            const state = this.generateRandomString(32);
            sessionStorage.setItem(SESSION_STORAGE_KEY_CODE_VERIFIER, codeVerifier);
            sessionStorage.setItem(SESSION_STORAGE_KEY_LOGIN_OPTIONS, JSON.stringify({
                clientId: options.clientId,
                redirectUrl: options.redirectUrl,
                issuerUrl: options.issuerUrl,
                tokenEndpoint: tokenEndpoint,
            }));
            sessionStorage.setItem(SESSION_STORAGE_KEY_STATE, state);
            const params = new URLSearchParams({
                response_type: 'code',
                client_id: options.clientId,
                redirect_uri: options.redirectUrl,
                code_challenge: codeChallenge,
                code_challenge_method: 'S256',
                state,
            });
            if (options.scopes && options.scopes.length > 0) {
                params.set('scope', options.scopes.join(' '));
            }
            if (options.loginHint) {
                params.set('login_hint', options.loginHint);
            }
            if (options.prompt) {
                params.set('prompt', options.prompt);
            }
            if (options.additionalParameters) {
                for (const [key, value] of Object.entries(options.additionalParameters)) {
                    params.set(key, value);
                }
            }
            window.location.href = `${authorizationEndpoint}?${params.toString()}`;
            // This promise never resolves because the page redirects
            // eslint-disable-next-line @typescript-eslint/no-empty-function
            return new Promise(() => { });
        }
        async logout(options) {
            const endSessionEndpoint = await this.resolveEndSessionEndpoint(options.issuerUrl, options.endSessionEndpoint);
            const params = new URLSearchParams();
            if (options.idToken) {
                params.set('id_token_hint', options.idToken);
            }
            if (options.postLogoutRedirectUrl) {
                params.set('post_logout_redirect_uri', options.postLogoutRedirectUrl);
            }
            if (options.additionalParameters) {
                for (const [key, value] of Object.entries(options.additionalParameters)) {
                    params.set(key, value);
                }
            }
            window.location.href = `${endSessionEndpoint}?${params.toString()}`;
            // This promise never resolves because the page redirects
            // eslint-disable-next-line @typescript-eslint/no-empty-function
            return new Promise(() => { });
        }
        async refreshToken(options) {
            const tokenEndpoint = await this.resolveTokenEndpoint(options.issuerUrl, options.tokenEndpoint);
            const body = new URLSearchParams({
                grant_type: 'refresh_token',
                client_id: options.clientId,
                refresh_token: options.refreshToken,
            });
            if (options.additionalParameters) {
                for (const [key, value] of Object.entries(options.additionalParameters)) {
                    body.set(key, value);
                }
            }
            const response = await fetch(tokenEndpoint, {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: body.toString(),
            });
            if (!response.ok) {
                const errorBody = await response.text();
                throw new core.CapacitorException(`Token refresh failed: ${errorBody}`, undefined);
            }
            const tokenResponse = await response.json();
            return this.mapTokenResponse(tokenResponse);
        }
        base64UrlDecode(input) {
            let base64 = input.replace(/-/g, '+').replace(/_/g, '/');
            while (base64.length % 4 !== 0) {
                base64 += '=';
            }
            return atob(base64);
        }
        async fetchDiscoveryDocument(issuerUrl) {
            const url = `${issuerUrl.replace(/\/$/, '')}/.well-known/openid-configuration`;
            const response = await fetch(url);
            if (!response.ok) {
                throw new core.CapacitorException('Failed to fetch the OpenID Connect discovery document.', undefined, { code: exports.ErrorCode.DiscoveryFailed });
            }
            return response.json();
        }
        generateCodeVerifier() {
            return this.generateRandomString(64);
        }
        async generateCodeChallenge(verifier) {
            const encoder = new TextEncoder();
            const data = encoder.encode(verifier);
            const digest = await crypto.subtle.digest('SHA-256', data);
            return btoa(String.fromCharCode(...new Uint8Array(digest)))
                .replace(/\+/g, '-')
                .replace(/\//g, '_')
                .replace(/=+$/, '');
        }
        generateRandomString(length) {
            const array = new Uint8Array(length);
            crypto.getRandomValues(array);
            return btoa(String.fromCharCode(...array))
                .replace(/\+/g, '-')
                .replace(/\//g, '_')
                .replace(/=+$/, '')
                .substring(0, length);
        }
        mapTokenResponse(tokenResponse) {
            const result = {
                accessToken: tokenResponse['access_token'],
            };
            if (tokenResponse['expires_in'] !== undefined) {
                result.accessTokenExpirationDate =
                    Date.now() + tokenResponse['expires_in'] * 1000;
            }
            if (tokenResponse['id_token'] !== undefined) {
                result.idToken = tokenResponse['id_token'];
            }
            if (tokenResponse['refresh_token'] !== undefined) {
                result.refreshToken = tokenResponse['refresh_token'];
            }
            if (tokenResponse['scope'] !== undefined) {
                result.scope = tokenResponse['scope'];
            }
            if (tokenResponse['token_type'] !== undefined) {
                result.tokenType = tokenResponse['token_type'];
            }
            return result;
        }
        async resolveAuthorizationEndpoint(issuerUrl, authorizationEndpoint) {
            if (authorizationEndpoint) {
                return authorizationEndpoint;
            }
            if (!issuerUrl) {
                throw new core.CapacitorException('Either issuerUrl or authorizationEndpoint must be provided.', undefined);
            }
            const doc = await this.fetchDiscoveryDocument(issuerUrl);
            return doc['authorization_endpoint'];
        }
        async resolveEndSessionEndpoint(issuerUrl, endSessionEndpoint) {
            if (endSessionEndpoint) {
                return endSessionEndpoint;
            }
            if (!issuerUrl) {
                throw new core.CapacitorException('Either issuerUrl or endSessionEndpoint must be provided.', undefined);
            }
            const doc = await this.fetchDiscoveryDocument(issuerUrl);
            return doc['end_session_endpoint'];
        }
        async resolveTokenEndpoint(issuerUrl, tokenEndpoint) {
            if (tokenEndpoint) {
                return tokenEndpoint;
            }
            if (!issuerUrl) {
                throw new core.CapacitorException('Either issuerUrl or tokenEndpoint must be provided.', undefined);
            }
            const doc = await this.fetchDiscoveryDocument(issuerUrl);
            return doc['token_endpoint'];
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        OauthWeb: OauthWeb
    });

    exports.Oauth = Oauth;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
