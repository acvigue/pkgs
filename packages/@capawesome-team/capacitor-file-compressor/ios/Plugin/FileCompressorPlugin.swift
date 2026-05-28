import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(FileCompressorPlugin)
public class FileCompressorPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "FileCompressorPlugin"
    public let jsName = "FileCompressor"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "compressImage", returnType: CAPPluginReturnPromise)
    ]

    private var implementation: FileCompressor?

    override public func load() {
        self.implementation = FileCompressor(plugin: self)
    }

    @objc func compressImage(_ call: CAPPluginCall) {
        do {
            let options = try CompressImageOptions(call)
            implementation?.compressImage(options, completion: { path in
                var result = JSObject()
                result["path"] = path
                call.resolve(result)
            })
        } catch {
            call.reject(error.localizedDescription)
        }
    }
}
