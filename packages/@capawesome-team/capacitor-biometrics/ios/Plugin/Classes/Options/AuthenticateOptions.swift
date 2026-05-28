import Capacitor

@objc public class AuthenticateOptions: NSObject {
    let allowDeviceCredential: Bool
    let cancelButtonText: String
    let iosFallbackButtonText: String
    let subtitle: String
    let title: String

    init(_ call: CAPPluginCall) {
        self.allowDeviceCredential = call.getBool("allowDeviceCredential") ?? false
        self.cancelButtonText = call.getString("cancelButtonText") ?? "Cancel"
        self.iosFallbackButtonText = call.getString("iosFallbackButtonText") ?? "Use Passcode"
        self.subtitle = call.getString("subtitle") ?? "Please authenticate using your biometrics"
        self.title = call.getString("title") ?? "Authentication required"
    }
}
