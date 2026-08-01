import AppAuth
import AuthenticationServices
import Foundation

@objc public class Oauth: NSObject {

    private var currentAuthorizationFlow: OIDExternalUserAgentSession?
    private var currentWebAuthSession: ASWebAuthenticationSession?
    private weak var plugin: OauthPlugin?

    init(_ plugin: OauthPlugin) {
        self.plugin = plugin
    }

    @objc public func resumeExternalUserAgentFlow(with url: URL) -> Bool {
        guard let currentAuthorizationFlow else {
            return false
        }
        return currentAuthorizationFlow.resumeExternalUserAgentFlow(with: url)
    }

    /// Presents a bare authorization request in an `ASWebAuthenticationSession` and
    /// returns the raw callback URL without performing a token exchange. The caller
    /// builds the complete authorization URL (state, PKCE challenge, extra params)
    /// and handles the response — for flows where the code is exchanged elsewhere
    /// (e.g. by a backend holding the client secret).
    ///
    /// HTTPS redirect URLs require iOS 17.4+ and the host to be a `webcredentials`
    /// associated domain. Custom-scheme redirect URLs work on all supported versions.
    @objc public func authorize(_ options: AuthorizeOptions, completion: @escaping (_ result: AuthorizeResult?, _ error: Error?) -> Void) {
        guard let authUrl = URL(string: options.url), let redirectUrl = URL(string: options.redirectUrl), let redirectScheme = redirectUrl.scheme else {
            completion(nil, CustomError.invalidUrl)
            return
        }

        DispatchQueue.main.async {
            let completionHandler: (URL?, Error?) -> Void = { callbackUrl, error in
                self.currentWebAuthSession = nil
                if let callbackUrl {
                    completion(AuthorizeResult(callbackUrl: callbackUrl.absoluteString), nil)
                } else if let error = error as? ASWebAuthenticationSessionError, error.code == .canceledLogin {
                    completion(nil, CustomError.userCanceled)
                } else {
                    completion(nil, error ?? CustomError.userCanceled)
                }
            }

            let session: ASWebAuthenticationSession
            if redirectScheme.lowercased() == "https" {
                guard #available(iOS 17.4, *), let host = redirectUrl.host else {
                    completion(nil, CustomError.invalidUrl)
                    return
                }
                session = ASWebAuthenticationSession(
                    url: authUrl,
                    callback: .https(host: host, path: redirectUrl.path),
                    completionHandler: completionHandler
                )
            } else {
                session = ASWebAuthenticationSession(
                    url: authUrl,
                    callbackURLScheme: redirectScheme,
                    completionHandler: completionHandler
                )
            }
            session.presentationContextProvider = self
            session.prefersEphemeralWebBrowserSession = options.prefersEphemeralWebBrowserSession
            self.currentWebAuthSession = session
            if !session.start() {
                self.currentWebAuthSession = nil
                completion(nil, CustomError.userCanceled)
            }
        }
    }

    @objc public func login(_ options: LoginOptions, completion: @escaping (_ result: LoginResult?, _ error: Error?) -> Void) {
        fetchServiceConfiguration(issuerUrl: options.issuerUrl, authorizationEndpoint: options.authorizationEndpoint, tokenEndpoint: options.tokenEndpoint, endSessionEndpoint: nil) { config, error in
            if let error = error {
                completion(nil, error)
                return
            }
            guard let config = config else {
                completion(nil, CustomError.discoveryFailed)
                return
            }

            guard let redirectUrl = URL(string: options.redirectUrl) else {
                completion(nil, CustomError.invalidUrl)
                return
            }
            var additionalParameters = options.additionalParameters
            if let loginHint = options.loginHint {
                additionalParameters["login_hint"] = loginHint
            }
            if let prompt = options.prompt {
                additionalParameters["prompt"] = prompt
            }
            if let uiLocales = options.uiLocales, !uiLocales.isEmpty {
                additionalParameters["ui_locales"] = uiLocales.joined(separator: " ")
            }
            let requestBuilder = OIDAuthorizationRequest(
                configuration: config,
                clientId: options.clientId,
                clientSecret: nil,
                scopes: options.scopes ?? [],
                redirectURL: redirectUrl,
                responseType: OIDResponseTypeCode,
                additionalParameters: additionalParameters
            )

            guard let viewController = self.plugin?.bridge?.viewController else {
                completion(nil, CustomError.userCanceled)
                return
            }

            let authStateCallback: (OIDAuthState?, Error?) -> Void = { authState, error in
                self.currentAuthorizationFlow = nil

                if let error = error as NSError? {
                    if error.domain == OIDGeneralErrorDomain && error.code == OIDErrorCode.userCanceledAuthorizationFlow.rawValue {
                        completion(nil, CustomError.userCanceled)
                    } else {
                        completion(nil, error)
                    }
                    return
                }

                guard let authState = authState,
                      let tokenResponse = authState.lastTokenResponse else {
                    completion(nil, CustomError.userCanceled)
                    return
                }

                let result = self.createLoginResult(tokenResponse)
                completion(result, nil)
            }

            if #available(iOS 17.4, *), redirectUrl.scheme?.lowercased() == "https", let host = redirectUrl.host {
                let userAgent = HttpsExternalUserAgent(
                    presentingViewController: viewController,
                    prefersEphemeralSession: options.prefersEphemeralWebBrowserSession,
                    callbackHost: host,
                    callbackPath: redirectUrl.path
                )
                self.currentAuthorizationFlow = OIDAuthState.authState(byPresenting: requestBuilder, externalUserAgent: userAgent, callback: authStateCallback)
            } else {
                self.currentAuthorizationFlow = OIDAuthState.authState(byPresenting: requestBuilder, presenting: viewController, prefersEphemeralSession: options.prefersEphemeralWebBrowserSession, callback: authStateCallback)
            }
        }
    }

    @objc public func logout(_ options: LogoutOptions, completion: @escaping (_ error: Error?) -> Void) {
        fetchServiceConfiguration(issuerUrl: options.issuerUrl, authorizationEndpoint: nil, tokenEndpoint: nil, endSessionEndpoint: options.endSessionEndpoint) { config, error in
            if let error = error {
                completion(error)
                return
            }
            guard let config = config else {
                completion(CustomError.discoveryFailed)
                return
            }

            let postLogoutRedirectUrl: URL
            if let urlString = options.postLogoutRedirectUrl {
                guard let url = URL(string: urlString) else {
                    completion(CustomError.invalidUrl)
                    return
                }
                postLogoutRedirectUrl = url
            } else {
                postLogoutRedirectUrl = URL(string: "https://placeholder.invalid")!
            }

            let endSessionRequest = OIDEndSessionRequest(
                configuration: config,
                idTokenHint: options.idToken ?? "",
                postLogoutRedirectURL: postLogoutRedirectUrl,
                additionalParameters: options.additionalParameters
            )

            guard let viewController = self.plugin?.bridge?.viewController else {
                completion(CustomError.userCanceled)
                return
            }

            let externalUserAgent: OIDExternalUserAgent
            if #available(iOS 17.4, *), options.postLogoutRedirectUrl != nil,
               postLogoutRedirectUrl.scheme?.lowercased() == "https", let host = postLogoutRedirectUrl.host {
                externalUserAgent = HttpsExternalUserAgent(
                    presentingViewController: viewController,
                    prefersEphemeralSession: options.prefersEphemeralWebBrowserSession,
                    callbackHost: host,
                    callbackPath: postLogoutRedirectUrl.path
                )
            } else {
                guard let userAgent = OIDExternalUserAgentIOS(presenting: viewController, prefersEphemeralSession: options.prefersEphemeralWebBrowserSession) else {
                    completion(CustomError.userCanceled)
                    return
                }
                externalUserAgent = userAgent
            }
            self.currentAuthorizationFlow = OIDAuthorizationService.present(endSessionRequest, externalUserAgent: externalUserAgent) { _, error in
                self.currentAuthorizationFlow = nil

                if let error = error as NSError? {
                    if error.domain == OIDGeneralErrorDomain && error.code == OIDErrorCode.userCanceledAuthorizationFlow.rawValue {
                        completion(CustomError.userCanceled)
                    } else {
                        completion(error)
                    }
                    return
                }

                completion(nil)
            }
        }
    }

    @objc public func refreshToken(_ options: RefreshTokenOptions, completion: @escaping (_ result: LoginResult?, _ error: Error?) -> Void) {
        fetchServiceConfiguration(issuerUrl: options.issuerUrl, authorizationEndpoint: nil, tokenEndpoint: options.tokenEndpoint, endSessionEndpoint: nil) { config, error in
            if let error = error {
                completion(nil, error)
                return
            }
            guard let config = config else {
                completion(nil, CustomError.discoveryFailed)
                return
            }

            let tokenRequest = OIDTokenRequest(
                configuration: config,
                grantType: OIDGrantTypeRefreshToken,
                authorizationCode: nil,
                redirectURL: nil,
                clientID: options.clientId,
                clientSecret: nil,
                scope: nil,
                refreshToken: options.refreshToken,
                codeVerifier: nil,
                additionalParameters: options.additionalParameters
            )

            OIDAuthorizationService.perform(tokenRequest) { tokenResponse, error in
                if let error = error {
                    completion(nil, error)
                    return
                }
                guard let tokenResponse = tokenResponse else {
                    completion(nil, CustomError.discoveryFailed)
                    return
                }

                let result = self.createLoginResult(tokenResponse)
                completion(result, nil)
            }
        }
    }

    @objc public func decodeIdToken(_ options: DecodeIdTokenOptions) throws -> DecodeIdTokenResult {
        let token = options.token
        let parts = token.components(separatedBy: ".")
        guard parts.count >= 2 else {
            throw CustomError.invalidIdToken
        }

        guard let headerData = self.base64UrlDecode(parts[0]),
              let payloadData = self.base64UrlDecode(parts[1]),
              let header = try? JSONSerialization.jsonObject(with: headerData) as? [String: Any],
              let payload = try? JSONSerialization.jsonObject(with: payloadData) as? [String: Any] else {
            throw CustomError.invalidIdToken
        }

        return DecodeIdTokenResult(header: header, payload: payload)
    }

    @objc public func getAccessTokenExpirationDate(_ options: GetAccessTokenExpirationDateOptions) -> GetAccessTokenExpirationDateResult {
        let millis = options.accessTokenExpirationDate
        let date = Date(timeIntervalSince1970: millis / 1000.0)
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        let dateString = formatter.string(from: date)
        return GetAccessTokenExpirationDateResult(date: dateString)
    }

    @objc public func isAccessTokenAvailable(_ options: IsAccessTokenAvailableOptions) -> IsAccessTokenAvailableResult {
        let accessToken = options.accessToken
        let isAvailable = accessToken != nil && !accessToken!.isEmpty
        return IsAccessTokenAvailableResult(isAvailable)
    }

    @objc public func isAccessTokenExpired(_ options: IsAccessTokenExpiredOptions) -> IsAccessTokenExpiredResult {
        let expirationDate = options.accessTokenExpirationDate
        let isExpired = Date().timeIntervalSince1970 * 1000.0 >= expirationDate
        return IsAccessTokenExpiredResult(isExpired)
    }

    @objc public func isRefreshTokenAvailable(_ options: IsRefreshTokenAvailableOptions) -> IsRefreshTokenAvailableResult {
        let refreshToken = options.refreshToken
        let isAvailable = refreshToken != nil && !refreshToken!.isEmpty
        return IsRefreshTokenAvailableResult(isAvailable)
    }

    private func base64UrlDecode(_ input: String) -> Data? {
        var base64 = input
            .replacingOccurrences(of: "-", with: "+")
            .replacingOccurrences(of: "_", with: "/")
        while base64.count % 4 != 0 {
            base64 += "="
        }
        return Data(base64Encoded: base64)
    }

    private func createLoginResult(_ tokenResponse: OIDTokenResponse) -> LoginResult {
        let accessToken = tokenResponse.accessToken ?? ""
        var expirationDate: NSNumber?
        if let expiresAt = tokenResponse.accessTokenExpirationDate {
            expirationDate = NSNumber(value: expiresAt.timeIntervalSince1970 * 1000.0)
        }
        let idToken = tokenResponse.idToken
        let refreshToken = tokenResponse.refreshToken
        let scope = tokenResponse.scope
        let tokenType = tokenResponse.tokenType
        return LoginResult(
            accessToken: accessToken,
            accessTokenExpirationDate: expirationDate,
            idToken: idToken,
            refreshToken: refreshToken,
            scope: scope,
            tokenType: tokenType
        )
    }

    private func presentationWindow() -> ASPresentationAnchor {
        return plugin?.bridge?.viewController?.view.window ?? ASPresentationAnchor()
    }

    private func fetchServiceConfiguration(
        issuerUrl: String?,
        authorizationEndpoint: String?,
        tokenEndpoint: String?,
        endSessionEndpoint: String?,
        completion: @escaping (OIDServiceConfiguration?, Error?) -> Void
    ) {
        if let issuerUrl = issuerUrl, let issuerURL = URL(string: issuerUrl) {
            OIDAuthorizationService.discoverConfiguration(forIssuer: issuerURL) { config, error in
                if let error = error {
                    completion(nil, CustomError.discoveryFailed)
                    return
                }
                completion(config, nil)
            }
        } else {
            let authEndpointURL: URL
            if let authorizationEndpoint = authorizationEndpoint {
                guard let url = URL(string: authorizationEndpoint) else {
                    completion(nil, CustomError.invalidUrl)
                    return
                }
                authEndpointURL = url
            } else {
                authEndpointURL = URL(string: "https://placeholder.invalid/authorize")!
            }
            let tokenEndpointURL: URL
            if let tokenEndpoint = tokenEndpoint {
                guard let url = URL(string: tokenEndpoint) else {
                    completion(nil, CustomError.invalidUrl)
                    return
                }
                tokenEndpointURL = url
            } else {
                tokenEndpointURL = URL(string: "https://placeholder.invalid/token")!
            }

            let config: OIDServiceConfiguration
            if let endSessionEndpoint = endSessionEndpoint, let endSessionURL = URL(string: endSessionEndpoint) {
                config = OIDServiceConfiguration(
                    authorizationEndpoint: authEndpointURL,
                    tokenEndpoint: tokenEndpointURL,
                    issuer: nil,
                    registrationEndpoint: nil,
                    endSessionEndpoint: endSessionURL
                )
            } else {
                config = OIDServiceConfiguration(
                    authorizationEndpoint: authEndpointURL,
                    tokenEndpoint: tokenEndpointURL
                )
            }
            completion(config, nil)
        }
    }
}

extension Oauth: ASWebAuthenticationPresentationContextProviding {

    public func presentationAnchor(for session: ASWebAuthenticationSession) -> ASPresentationAnchor {
        return presentationWindow()
    }
}
