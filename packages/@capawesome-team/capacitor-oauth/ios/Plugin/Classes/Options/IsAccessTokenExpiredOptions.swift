import Foundation
import Capacitor

@objc public class IsAccessTokenExpiredOptions: NSObject {
    let accessTokenExpirationDate: Double

    init(_ call: CAPPluginCall) {
        self.accessTokenExpirationDate = call.getDouble("accessTokenExpirationDate") ?? 0
    }
}
