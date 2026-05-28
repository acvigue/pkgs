import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(ShareTargetPlugin)
public class ShareTargetPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "ShareTargetPlugin"
    public let jsName = "ShareTarget"
    public let pluginMethods: [CAPPluginMethod] = []

    public static let shareReceivedEvent = "shareReceived"
    private let implementation = ShareTarget()
    private static var pendingEvent: ShareReceivedEvent?
    private static weak var pluginInstance: ShareTargetPlugin?

    override public func load() {
        ShareTargetPlugin.pluginInstance = self

        // If there's a pending event, process it
        if let pendingEvent = ShareTargetPlugin.pendingEvent {
            ShareTargetPlugin.notifyShareReceived(pendingEvent)
            ShareTargetPlugin.pendingEvent = nil
        }
    }

    @objc public static func handleOpenUrl(_ url: URL) -> Bool {
        guard let components = URLComponents(url: url, resolvingAgainstBaseURL: false),
              let queryItems = components.queryItems else {
            return false
        }

        var title = ""
        var textValues = [String]()
        var fileData: [Int: (uri: String?, name: String?, mimeType: String?)] = [:]

        for item in queryItems {
            if item.name == "title" {
                title = item.value ?? ""
            } else if item.name == "text" {
                if let value = item.value {
                    textValues.append(value)
                }
            } else if item.name.hasPrefix("fileUri") {
                let indexString = String(item.name.dropFirst("fileUri".count))
                if let index = Int(indexString) {
                    if fileData[index] == nil {
                        fileData[index] = (nil, nil, nil)
                    }
                    fileData[index]?.uri = item.value
                }
            } else if item.name.hasPrefix("fileName") {
                let indexString = String(item.name.dropFirst("fileName".count))
                if let index = Int(indexString) {
                    if fileData[index] == nil {
                        fileData[index] = (nil, nil, nil)
                    }
                    fileData[index]?.name = item.value
                }
            } else if item.name.hasPrefix("fileMimeType") {
                let indexString = String(item.name.dropFirst("fileMimeType".count))
                if let index = Int(indexString) {
                    if fileData[index] == nil {
                        fileData[index] = (nil, nil, nil)
                    }
                    fileData[index]?.mimeType = item.value
                }
            }
        }

        let texts = textValues.isEmpty ? nil : textValues

        var sharedFiles: [SharedFile] = []
        for (_, fileInfo) in fileData.sorted(by: { $0.key < $1.key }) {
            if let uri = fileInfo.uri {
                let sharedFile = SharedFile(mimeType: fileInfo.mimeType, name: fileInfo.name, uri: uri)
                sharedFiles.append(sharedFile)
            }
        }
        let files = sharedFiles.isEmpty ? nil : sharedFiles

        if texts != nil || files != nil {
            let event = ShareReceivedEvent(title: title, texts: texts, files: files)
            notifyShareReceived(event)
            return true
        }
        return false
    }

    @objc public static func notifyShareReceived(_ event: ShareReceivedEvent) {
        if let instance = pluginInstance {
            if let event = event.toJSObject() as? JSObject {
                instance.notifyListeners(ShareTargetPlugin.shareReceivedEvent, data: event, retainUntilConsumed: true)
            }
        } else {
            // Store the data until the plugin is loaded
            pendingEvent = event
        }
    }
}
