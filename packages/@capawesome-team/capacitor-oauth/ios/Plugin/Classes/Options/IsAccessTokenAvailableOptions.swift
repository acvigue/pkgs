import Foundation
import Capacitor

@objc public class IsAccessTokenAvailableOptions: NSObject {
    let accessToken: String?

    init(_ call: CAPPluginCall) {
        self.accessToken = call.getString("accessToken")
    }
}
