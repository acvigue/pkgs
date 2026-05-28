import Foundation
import Capacitor

@objc public class InitializeOptions: NSObject {
    public let isPeripheralMode: Bool

    init(_ call: CAPPluginCall) {
        let mode = call.getString("mode") ?? "central"
        isPeripheralMode = mode == "peripheral"
    }

    init(isPeripheralMode: Bool) {
        self.isPeripheralMode = isPeripheralMode
    }
}
