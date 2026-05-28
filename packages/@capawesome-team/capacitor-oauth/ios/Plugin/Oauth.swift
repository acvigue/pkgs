import AppAuth
import Foundation

@objc public class Oauth: NSObject {

    private var currentAuthorizationFlow: OIDExternalUserAgentSession?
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

            self.currentAuthorizationFlow = OIDAuthState.authState(byPresenting: requestBuilder, presenting: viewController, prefersEphemeralSession: options.prefersEphemeralWebBrowserSession) { authState, error in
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

            guard let userAgent = OIDExternalUserAgentIOS(presenting: viewController, prefersEphemeralSession: options.prefersEphemeralWebBrowserSession) else {
                completion(CustomError.userCanceled)
                return
            }
            self.currentAuthorizationFlow = OIDAuthorizationService.present(endSessionRequest, externalUserAgent: userAgent) { _, error in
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
