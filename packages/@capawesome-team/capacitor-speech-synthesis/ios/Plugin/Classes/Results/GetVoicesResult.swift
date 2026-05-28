import Foundation
import Capacitor
import AVFoundation

@objc public class GetVoicesResult: NSObject, Result {
    let voices: [AVSpeechSynthesisVoice]

    init(voices: [AVSpeechSynthesisVoice]) {
        self.voices = voices
    }

    public func toJSObject() -> AnyObject {
        var voicesResult = JSArray()
        for voice in voices {
            var voiceResult = JSObject()
            if voice.gender == AVSpeechSynthesisVoiceGender.female {
                voiceResult["gender"] = "female"
            } else if voice.gender == AVSpeechSynthesisVoiceGender.male {
                voiceResult["gender"] = "male"
            }
            voiceResult["id"] = voice.identifier
            voiceResult["isNetworkConnectionRequired"] = voice.quality != AVSpeechSynthesisVoiceQuality.default
            voiceResult["language"] = voice.language
            voiceResult["name"] = voice.name
            voicesResult.append(voiceResult)
        }

        var result = JSObject()
        result["voices"] = voicesResult
        return result as AnyObject
    }
}
