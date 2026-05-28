import Foundation
import Capacitor

@objc public class IsRefreshTokenAvailableOptions: NSObject {
    let refreshToken: String?

    init(_ call: CAPPluginCall) {
        self.refreshToken = call.getString("refreshToken")
    }
}
