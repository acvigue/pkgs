import Foundation
import Capacitor

@objc public class ShareReceivedEvent: NSObject, Result {
    private let title: String
    private let texts: [String]?
    private let files: [SharedFile]?

    init(title: String = "", texts: [String]? = nil, files: [SharedFile]? = nil) {
        self.title = title
        self.texts = texts
        self.files = files
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()

        result["title"] = title

        if let texts = texts {
            var textsResult = JSArray()
            for text in texts {
                textsResult.append(text)
            }
            result["texts"] = textsResult
        }

        if let files = files {
            var filesResult = JSArray()
            for file in files {
                if let fileObject = file.toJSObject() as? JSObject {
                    filesResult.append(fileObject)
                }
            }
            result["files"] = filesResult
        }

        return result as AnyObject
    }
}
