import Foundation
import Capacitor

@objc public class LoginResult: NSObject, Result {
    private let accessToken: String
    private let accessTokenExpirationDate: NSNumber?
    private let idToken: String?
    private let refreshToken: String?
    private let scope: String?
    private let tokenType: String?

    init(
        accessToken: String,
        accessTokenExpirationDate: NSNumber?,
        idToken: String?,
        refreshToken: String?,
        scope: String?,
        tokenType: String?
    ) {
        self.accessToken = accessToken
        self.accessTokenExpirationDate = accessTokenExpirationDate
        self.idToken = idToken
        self.refreshToken = refreshToken
        self.scope = scope
        self.tokenType = tokenType
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["accessToken"] = accessToken
        if let accessTokenExpirationDate = accessTokenExpirationDate {
            result["accessTokenExpirationDate"] = accessTokenExpirationDate.doubleValue
        }
        if let idToken = idToken {
            result["idToken"] = idToken
        }
        if let refreshToken = refreshToken {
            result["refreshToken"] = refreshToken
        }
        if let scope = scope {
            result["scope"] = scope
        }
        if let tokenType = tokenType {
            result["tokenType"] = tokenType
        }
        return result as AnyObject
    }
}
