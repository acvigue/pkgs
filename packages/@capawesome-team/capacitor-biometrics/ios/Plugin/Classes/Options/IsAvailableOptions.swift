import Capacitor

@objc public class IsAvailableOptions: NSObject {
    let allowDeviceCredential: Bool

    init(_ call: CAPPluginCall) {
        self.allowDeviceCredential = call.getBool("allowDeviceCredential") ?? false
    }
}
