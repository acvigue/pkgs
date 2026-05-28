import Foundation
import Capacitor

@objc public class RefreshTokenOptions: NSObject {
    let issuerUrl: String?
    let tokenEndpoint: String?
    let clientId: String
    let refreshToken: String
    let additionalParameters: [String: String]

    init(_ call: CAPPluginCall) throws {
        self.issuerUrl = call.getString("issuerUrl")
        self.tokenEndpoint = call.getString("tokenEndpoint")
        self.clientId = try RefreshTokenOptions.getClientIdFromCall(call)
        self.refreshToken = try RefreshTokenOptions.getRefreshTokenFromCall(call)
        self.additionalParameters = call.getObject("additionalParameters") as? [String: String] ?? [:]

        super.init()

        if self.issuerUrl == nil && self.tokenEndpoint == nil {
            throw CustomError.tokenEndpointMissing
        }
    }

    private static func getClientIdFromCall(_ call: CAPPluginCall) throws -> String {
        guard let clientId = call.getString("clientId") else {
            throw CustomError.clientIdMissing
        }
        return clientId
    }

    private static func getRefreshTokenFromCall(_ call: CAPPluginCall) throws -> String {
        guard let refreshToken = call.getString("refreshToken") else {
            throw CustomError.refreshTokenMissing
        }
        return refreshToken
    }
}
