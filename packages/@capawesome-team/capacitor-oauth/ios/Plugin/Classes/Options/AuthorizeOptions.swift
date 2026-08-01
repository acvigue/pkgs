import Foundation
import Capacitor

@objc public class AuthorizeOptions: NSObject {
    let url: String
    let redirectUrl: String
    let prefersEphemeralWebBrowserSession: Bool

    init(_ call: CAPPluginCall) throws {
        self.url = try AuthorizeOptions.getUrlFromCall(call)
        self.redirectUrl = try AuthorizeOptions.getRedirectUrlFromCall(call)
        self.prefersEphemeralWebBrowserSession = call.getBool("prefersEphemeralWebBrowserSession", false)

        super.init()
    }

    private static func getUrlFromCall(_ call: CAPPluginCall) throws -> String {
        guard let url = call.getString("url") else {
            throw CustomError.invalidUrl
        }
        return url
    }

    private static func getRedirectUrlFromCall(_ call: CAPPluginCall) throws -> String {
        guard let redirectUrl = call.getString("redirectUrl") else {
            throw CustomError.redirectUrlMissing
        }
        return redirectUrl
    }
}
