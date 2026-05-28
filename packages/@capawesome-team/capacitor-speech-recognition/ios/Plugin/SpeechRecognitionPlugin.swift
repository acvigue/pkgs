import Foundation
import Speech
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(SpeechRecognitionPlugin)
public class SpeechRecognitionPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "SpeechRecognitionPlugin"
    public let jsName = "SpeechRecognition"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "getLanguages", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getOnDeviceLanguages", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "downloadOnDeviceLanguage", returnType: CAPPluginReturnCallback),
        CAPPluginMethod(name: "isAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isListening", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "startListening", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "stopListening", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "checkPermissions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "requestPermissions", returnType: CAPPluginReturnPromise)
    ]
    public static let eventEnd = "end"
    public static let eventSoundLevel = "soundLevel"
    public static let eventError = "error"
    public static let eventPartialResult = "partialResult"
    public static let eventResult = "result"
    public static let eventStart = "start"
    public static let permissionAudioRecording = "audioRecording"
    public static let permissionRecordAudio = "recordAudio"
    public static let permissionSpeechRecognition = "speechRecognition"
    public static let tag = "SpeechRecognition"

    private var implementation: SpeechRecognition?

    override public func load() {
        self.implementation = SpeechRecognition(plugin: self)
    }

    @objc func getLanguages(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSSpeechRecognitionUsageDescription") || !hasUsageDescription(forKey: "NSMicrophoneUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        implementation?.getLanguages(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func getOnDeviceLanguages(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSSpeechRecognitionUsageDescription") || !hasUsageDescription(forKey: "NSMicrophoneUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        implementation?.getOnDeviceLanguages(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func downloadOnDeviceLanguage(_ call: CAPPluginCall) {
        call.keepAlive = true

        if !hasUsageDescription(forKey: "NSSpeechRecognitionUsageDescription") || !hasUsageDescription(forKey: "NSMicrophoneUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        do {
            let options = try DownloadOnDeviceLanguageOptions(call: call)
            implementation?.downloadOnDeviceLanguage(options, completion: { result, error, releaseCall in
                if let error = error {
                    self.rejectCall(call, error)
                    if releaseCall {
                        self.bridge?.releaseCall(call)
                    }
                    return
                }
                if let result = result?.toJSObject() as? JSObject {
                    call.resolve(result)
                }
                if releaseCall {
                    self.bridge?.releaseCall(call)
                }
            })
        } catch {
            rejectCall(call, error)
            bridge?.releaseCall(call)
        }
    }

    @objc func isAvailable(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSSpeechRecognitionUsageDescription") || !hasUsageDescription(forKey: "NSMicrophoneUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        implementation?.isAvailable(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func isListening(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSSpeechRecognitionUsageDescription") || !hasUsageDescription(forKey: "NSMicrophoneUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        implementation?.isListening(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func startListening(_ call: CAPPluginCall) {
        let useSpeechTranscriber = call.getBool("useSpeechTranscriber") ?? false

        if useSpeechTranscriber {
            // SpeechTranscriber only requires microphone permission
            if !hasUsageDescription(forKey: "NSMicrophoneUsageDescription") {
                rejectCall(call, CustomError.privacyDescriptionsMissing)
                return
            }
            let statuses = currentPermissionStatuses()
            if statuses.audio != "granted" {
                requestMissingAudioPermission(call: call)
                return
            }
        } else {
            if !hasUsageDescription(forKey: "NSSpeechRecognitionUsageDescription") || !hasUsageDescription(forKey: "NSMicrophoneUsageDescription") {
                rejectCall(call, CustomError.privacyDescriptionsMissing)
                return
            }
            let statuses = currentPermissionStatuses()
            if statuses.audio != "granted" || statuses.speech != "granted" {
                requestMissingPermissions(permissions: statuses, call: call)
                return
            }
        }

        let options = StartListeningOptions(call: call)
        implementation?.startListening(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, nil)
            }
        })
    }

    @objc func stopListening(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSSpeechRecognitionUsageDescription") || !hasUsageDescription(forKey: "NSMicrophoneUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        let options = StopListeningOptions(call: call)
        implementation?.stopListening(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, nil)
            }
        })
    }

    @objc override public func checkPermissions(_ call: CAPPluginCall) {
        let statuses = currentPermissionStatuses()
        var result = JSObject()
        result[SpeechRecognitionPlugin.permissionAudioRecording] = statuses.audio
        result[SpeechRecognitionPlugin.permissionRecordAudio] = statuses.speech
        result[SpeechRecognitionPlugin.permissionSpeechRecognition] = statuses.speech
        call.resolve(result)
    }

    @objc override public func requestPermissions(_ call: CAPPluginCall) {
        var permissions = call.getArray("permissions", String.self) ?? []
        if permissions.isEmpty {
            permissions = [SpeechRecognitionPlugin.permissionRecordAudio]
        }
        let group = DispatchGroup()
        if permissions.contains(SpeechRecognitionPlugin.permissionRecordAudio) || permissions.contains(SpeechRecognitionPlugin.permissionSpeechRecognition) {
            if SFSpeechRecognizer.authorizationStatus() == .notDetermined {
                group.enter()
                SFSpeechRecognizer.requestAuthorization { _ in
                    group.leave()
                }
            }
        }
        if permissions.contains(SpeechRecognitionPlugin.permissionAudioRecording) {
            if #available(iOS 17.0, *) {
                if AVAudioApplication.shared.recordPermission == .undetermined {
                    group.enter()
                    AVAudioApplication.requestRecordPermission { _ in
                        group.leave()
                    }
                }
            } else {
                if AVAudioSession.sharedInstance().recordPermission == .undetermined {
                    group.enter()
                    AVAudioSession.sharedInstance().requestRecordPermission { _ in
                        group.leave()
                    }
                }
            }
        }
        group.notify(queue: DispatchQueue.main) {
            self.checkPermissions(call)
        }
    }

    func notifyEndListeners() {
        notifyListeners(SpeechRecognitionPlugin.eventEnd, data: nil)
    }

    func notifyErrorListeners(_ event: ErrorEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(SpeechRecognitionPlugin.eventError, data: event)
        }
    }

    func notifyPartialResultListeners(_ event: PartialResultEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(SpeechRecognitionPlugin.eventPartialResult, data: event)
        }
    }

    func notifyResultListeners(_ event: ResultEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(SpeechRecognitionPlugin.eventResult, data: event)
        }
    }

    func notifySoundLevelListeners(_ event: SoundLevelEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(SpeechRecognitionPlugin.eventSoundLevel, data: event)
        }
    }

    func notifyStartListeners() {
        notifyListeners(SpeechRecognitionPlugin.eventStart, data: nil)
    }

    private func hasUsageDescription(forKey key: String) -> Bool {
        return Bundle.main.object(forInfoDictionaryKey: key) is String
    }

    private func currentPermissionStatuses() -> (speech: String, audio: String) {
        let speechStatus: String
        switch SFSpeechRecognizer.authorizationStatus() {
        case .notDetermined:
            speechStatus = "prompt"
        case .denied, .restricted:
            speechStatus = "denied"
        case .authorized:
            speechStatus = "granted"
        @unknown default:
            speechStatus = "prompt"
        }

        let audioStatus: String
        if #available(iOS 17.0, *) {
            switch AVAudioApplication.shared.recordPermission {
            case .undetermined:
                audioStatus = "prompt"
            case .denied:
                audioStatus = "denied"
            case .granted:
                audioStatus = "granted"
            @unknown default:
                audioStatus = "prompt"
            }
        } else {
            switch AVAudioSession.sharedInstance().recordPermission {
            case .undetermined:
                audioStatus = "prompt"
            case .denied:
                audioStatus = "denied"
            case .granted:
                audioStatus = "granted"
            @unknown default:
                audioStatus = "prompt"
            }
        }

        return (speech: speechStatus, audio: audioStatus)
    }

    private func requestMissingPermissions(permissions: (speech: String, audio: String), call: CAPPluginCall) {
        let group = DispatchGroup()

        if permissions.audio == "denied" {
            rejectCall(call, CustomError.audioRecordingPermissionDenied)
            return
        }
        if permissions.speech == "denied" {
            rejectCall(call, CustomError.speechRecognitionPermissionDenied)
            return
        }

        if permissions.speech != "granted" {
            group.enter()
            SFSpeechRecognizer.requestAuthorization { _ in
                group.leave()
            }
        }
        if permissions.audio != "granted" {
            if #available(iOS 17.0, *) {
                group.enter()
                AVAudioApplication.requestRecordPermission { _ in
                    group.leave()
                }
            } else {
                group.enter()
                AVAudioSession.sharedInstance().requestRecordPermission { _ in
                    group.leave()
                }
            }
        }

        group.notify(queue: DispatchQueue.main) {
            let resolvedStatuses = self.currentPermissionStatuses()
            if resolvedStatuses.speech == "granted" && resolvedStatuses.audio == "granted" {
                switch call.methodName {
                case "startListening":
                    self.startListening(call)
                default:
                    break
                }
            } else if resolvedStatuses.speech != "granted" && resolvedStatuses.audio != "granted" {
                self.rejectCall(call, CustomError.allPermissionsDenied)
            } else if resolvedStatuses.speech != "granted" {
                self.rejectCall(call, CustomError.speechRecognitionPermissionDenied)
            } else {
                self.rejectCall(call, CustomError.audioRecordingPermissionDenied)
            }
        }
    }

    private func requestMissingAudioPermission(call: CAPPluginCall) {
        let statuses = currentPermissionStatuses()
        if statuses.audio == "denied" {
            rejectCall(call, CustomError.audioRecordingPermissionDenied)
            return
        }
        let group = DispatchGroup()
        if statuses.audio != "granted" {
            if #available(iOS 17.0, *) {
                group.enter()
                AVAudioApplication.requestRecordPermission { _ in
                    group.leave()
                }
            } else {
                group.enter()
                AVAudioSession.sharedInstance().requestRecordPermission { _ in
                    group.leave()
                }
            }
        }
        group.notify(queue: DispatchQueue.main) {
            let resolved = self.currentPermissionStatuses()
            if resolved.audio == "granted" {
                self.startListening(call)
            } else {
                self.rejectCall(call, CustomError.audioRecordingPermissionDenied)
            }
        }
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", SpeechRecognitionPlugin.tag, "] ", error)
        call.reject(error.localizedDescription)
    }

    private func resolveCall(_ call: CAPPluginCall, _ result: Result?) {
        if let result = result?.toJSObject() as? JSObject {
            call.resolve(result)
        } else {
            call.resolve()
        }
    }
}
