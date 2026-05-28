import Foundation
import Capacitor

@objc public class LoginOptions: NSObject {
    let additionalParameters: [String: String]
    let authorizationEndpoint: String?
    let clientId: String
    let issuerUrl: String?
    let loginHint: String?
    let prefersEphemeralWebBrowserSession: Bool
    let prompt: String?
    let redirectUrl: String
    let scopes: [String]?
    let tokenEndpoint: String?
    let uiLocales: [String]?

    init(_ call: CAPPluginCall) throws {
        self.additionalParameters = call.getObject("additionalParameters") as? [String: String] ?? [:]
        self.authorizationEndpoint = call.getString("authorizationEndpoint")
        self.clientId = try LoginOptions.getClientIdFromCall(call)
        self.issuerUrl = call.getString("issuerUrl")
        self.loginHint = call.getString("loginHint")
        self.prefersEphemeralWebBrowserSession = call.getBool("prefersEphemeralWebBrowserSession", false)
        self.prompt = call.getString("prompt")
        self.redirectUrl = try LoginOptions.getRedirectUrlFromCall(call)
        self.scopes = call.getArray("scopes")?.compactMap { $0 as? String }
        self.tokenEndpoint = call.getString("tokenEndpoint")
        self.uiLocales = call.getArray("uiLocales")?.compactMap { $0 as? String }

        super.init()

        if self.issuerUrl == nil && (self.authorizationEndpoint == nil || self.tokenEndpoint == nil) {
            throw CustomError.authorizationEndpointMissing
        }
    }

    private static func getClientIdFromCall(_ call: CAPPluginCall) throws -> String {
        guard let clientId = call.getString("clientId") else {
            throw CustomError.clientIdMissing
        }
        return clientId
    }

    private static func getRedirectUrlFromCall(_ call: CAPPluginCall) throws -> String {
        guard let redirectUrl = call.getString("redirectUrl") else {
            throw CustomError.redirectUrlMissing
        }
        return redirectUrl
    }
}
