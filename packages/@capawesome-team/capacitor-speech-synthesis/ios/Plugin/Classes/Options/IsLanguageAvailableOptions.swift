import Foundation
import Capacitor

@objc public class IsLanguageAvailableOptions: NSObject {
    public let language: String

    init(call: CAPPluginCall) throws {
        self.language = try IsLanguageAvailableOptions.getLanguage(call)
    }

    private static func getLanguage(_ call: CAPPluginCall) throws -> String {
        guard let language = call.getString("language") else {
            throw CustomError.languageMissing
        }
        return language
    }
}
