import Foundation
import Capacitor

@objc public class LogoutOptions: NSObject {
    let additionalParameters: [String: String]
    let endSessionEndpoint: String?
    let idToken: String?
    let issuerUrl: String?
    let postLogoutRedirectUrl: String?
    let prefersEphemeralWebBrowserSession: Bool

    init(_ call: CAPPluginCall) throws {
        self.additionalParameters = call.getObject("additionalParameters") as? [String: String] ?? [:]
        self.endSessionEndpoint = call.getString("endSessionEndpoint")
        self.idToken = call.getString("idToken")
        self.issuerUrl = call.getString("issuerUrl")
        self.postLogoutRedirectUrl = call.getString("postLogoutRedirectUrl")
        self.prefersEphemeralWebBrowserSession = call.getBool("prefersEphemeralWebBrowserSession", false)

        super.init()

        if self.issuerUrl == nil && self.endSessionEndpoint == nil {
            throw CustomError.endSessionEndpointMissing
        }
    }
}
