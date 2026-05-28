import Foundation
import Capacitor

@objc public class ConnectOptions: NSObject {
    private var autoReconnect: Bool
    private var deviceId: String

    init(deviceId: String, autoReconnect: Bool) {
        self.autoReconnect = autoReconnect
        self.deviceId = deviceId
    }

    func getAutoReconnect() -> Bool {
        return autoReconnect
    }

    func getDeviceId() -> String {
        return deviceId
    }
}
