import Foundation
import AVFoundation
import Capacitor

@objc public class ActivateAudioSessionOptions: NSObject {
    public let category: AVAudioSession.Category

    init(call: CAPPluginCall) throws {
        guard let categoryString = call.getString("category") else {
            throw CustomError.categoryMissing
        }
        let audioSessionCategory = AudioSessionCategory(rawValue: categoryString)
        if audioSessionCategory == nil {
            throw CustomError.categoryInvalid
        }
        self.category = audioSessionCategory!.toAVAudioSessionCategory()
    }
}
