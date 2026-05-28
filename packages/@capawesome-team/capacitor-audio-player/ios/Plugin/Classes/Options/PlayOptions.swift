import Capacitor

@objc public class PlayOptions: NSObject {
    let loop: Bool
    let position: TimeInterval?
    let rate: Float
    let uri: URL
    let volume: Float?

    init(_ call: CAPPluginCall) throws {
        self.loop = call.getBool("loop") ?? false
        self.position = PlayOptions.getPositionFromCall(call)
        self.rate = call.getFloat("rate") ?? 1.0
        if let src = call.getString("src") {
            self.uri = try PlayOptions.resolveSrc(src)
        } else if let uri = call.getString("uri") {
            self.uri = try PlayOptions.resolveUrl(uri)
        } else {
            throw CustomError.srcOrUriMissing
        }
        self.volume = try PlayOptions.getVolumeFromCall(call)
    }

    private static func getPositionFromCall(_ call: CAPPluginCall) -> TimeInterval? {
        if let positionMs = call.getInt("position") {
            return TimeInterval(Double(positionMs) / 1000.0)
        }
        return nil
    }

    private static func getVolumeFromCall(_ call: CAPPluginCall) throws -> Float? {
        if let volume = call.getInt("volume") {
            return Float(clamp(volume, 0, 100)) / 100.0
        }
        return nil
    }

    private static func clamp<T: Comparable>(_ value: T, _ minVal: T, _ maxVal: T) -> T {
        return max(minVal, min(maxVal, value))
    }

    private static func resolveSrc(_ src: String) throws -> URL {
        var trimmedSrc = src.trimmingCharacters(in: .whitespaces)

        if trimmedSrc.isEmpty {
            throw CustomError.invalidSrc
        }

        if trimmedSrc.hasPrefix("http://") || trimmedSrc.hasPrefix("https://") {
            guard let url = URL(string: trimmedSrc) else {
                throw CustomError.invalidSrc
            }
            return url
        }

        if trimmedSrc.hasPrefix("/") {
            trimmedSrc = "public" + trimmedSrc
        } else {
            trimmedSrc = "public/" + trimmedSrc
        }

        guard let resourceURL = Bundle.main.resourceURL else {
            throw CustomError.invalidSrc
        }

        let url = resourceURL.appendingPathComponent(trimmedSrc)
        return url
    }

    private static func resolveUrl(_ uri: String) throws -> URL {
        // Accept file:// URLs or absolute paths
        if let url = URL(string: uri), url.isFileURL {
            return url
        }
        if uri.hasPrefix("/") {
            return URL(fileURLWithPath: uri)
        }
        throw CustomError.invalidUri
    }
}
