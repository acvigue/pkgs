import Capacitor

@objc public class SetVolumeOptions: NSObject {
    let volume: Float

    init(_ call: CAPPluginCall) throws {
        self.volume = try SetVolumeOptions.getVolumeFromCall(call)
    }

    private static func getVolumeFromCall(_ call: CAPPluginCall) throws -> Float {
        guard let volume = call.getInt("volume") else {
            throw CustomError.volumeMissing
        }
        return Float(clamp(volume, 0, 100)) / 100.0
    }

    private static func clamp<T: Comparable>(_ value: T, _ minVal: T, _ maxVal: T) -> T {
        return max(minVal, min(maxVal, value))
    }
}
