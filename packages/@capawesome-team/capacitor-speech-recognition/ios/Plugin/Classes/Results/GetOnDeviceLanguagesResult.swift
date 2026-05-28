import Foundation
import Capacitor

@objc public class GetOnDeviceLanguagesResult: NSObject, Result {
    let installedLanguages: [String]
    let supportedLanguages: [String]

    init(installedLanguages: [String], supportedLanguages: [String]) {
        self.installedLanguages = installedLanguages
        self.supportedLanguages = supportedLanguages
    }

    public func toJSObject() -> AnyObject {
        var installedLanguagesResult = JSArray()
        for language in installedLanguages {
            installedLanguagesResult.append(language)
        }

        var supportedLanguagesResult = JSArray()
        for language in supportedLanguages {
            supportedLanguagesResult.append(language)
        }

        var result = JSObject()
        result["installedLanguages"] = installedLanguagesResult
        result["supportedLanguages"] = supportedLanguagesResult
        return result as AnyObject
    }
}
