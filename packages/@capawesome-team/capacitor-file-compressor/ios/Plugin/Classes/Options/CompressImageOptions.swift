import Capacitor

@objc public class CompressImageOptions: NSObject {
    var height: Double?
    let mimeType: String
    let path: String
    let url: URL
    let quality: Float
    var width: Double?

    init(_ call: CAPPluginCall) throws {
        self.height = call.getDouble("height")
        self.mimeType = call.getString("mimeType") ?? "image/jpeg"
        if self.mimeType != "image/jpeg" {
            throw CustomError.mimeTypeNotSupported
        }
        guard let path = call.getString("path") else {
            throw CustomError.pathMissing
        }
        self.path = path
        guard let url = CompressImageOptions.getFileUrlByPath(path) else {
            throw CustomError.fileNotExist
        }
        self.url = url
        self.quality = call.getFloat("quality") ?? 0.6
        self.width = call.getDouble("width")
    }

    private static func getFileUrlByPath(_ path: String) -> URL? {
        guard let url = URL.init(string: path) else {
            return nil
        }
        if FileManager.default.fileExists(atPath: url.path) {
            return url
        } else {
            return nil
        }
    }
}
