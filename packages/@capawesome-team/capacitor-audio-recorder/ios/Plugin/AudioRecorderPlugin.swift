import Foundation
import Capacitor
import AVFoundation

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(AudioRecorderPlugin)
public class AudioRecorderPlugin: CAPPlugin, CAPBridgedPlugin {
    public static let tag = "AudioRecorderPlugin"

    private static let permissionRecordAudio = "recordAudio"

    public let identifier = "AudioRecorderPlugin"
    public let jsName = "AudioRecorder"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "cancelRecording", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getRecordingStatus", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "pauseRecording", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "resumeRecording", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "startRecording", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "stopRecording", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "checkPermissions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "requestPermissions", returnType: CAPPluginReturnPromise)
    ]

    private let eventRecordingError = "recordingError"
    private let eventRecordingPaused = "recordingPaused"
    private let eventRecordingResumed = "recordingResumed"
    private let eventRecordingStopped = "recordingStopped"

    private var implementation: AudioRecorder?

    override public func load() {
        self.implementation = AudioRecorder(plugin: self)
    }

    @objc public func cancelRecording(_ call: CAPPluginCall) {
        if !isRecordAudioPermissionGranted() {
            requestRecordAudioPermission(call)
            return
        }

        implementation?.cancelRecording(completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc public func getRecordingStatus(_ call: CAPPluginCall) {
        implementation?.getRecordingStatus(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc public func pauseRecording(_ call: CAPPluginCall) {
        if !isRecordAudioPermissionGranted() {
            requestRecordAudioPermission(call)
            return
        }

        implementation?.pauseRecording(completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc public func resumeRecording(_ call: CAPPluginCall) {
        if !isRecordAudioPermissionGranted() {
            requestRecordAudioPermission(call)
            return
        }

        implementation?.resumeRecording(completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc public func startRecording(_ call: CAPPluginCall) {
        if !isRecordAudioPermissionGranted() {
            requestRecordAudioPermission(call)
            return
        }

        let options = StartRecordingOptions(call)

        implementation?.startRecording(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc public func stopRecording(_ call: CAPPluginCall) {
        if !isRecordAudioPermissionGranted() {
            requestRecordAudioPermission(call)
            return
        }

        implementation?.stopRecording(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc override public func checkPermissions(_ call: CAPPluginCall) {
        var status: String?
        switch AVAudioSession.sharedInstance().recordPermission {
        case .undetermined:
            status = "prompt"
        case .denied:
            status = "denied"
        case .granted:
            status = "granted"
        @unknown default:
            status = "prompt"
        }
        var result = JSObject()
        result[AudioRecorderPlugin.permissionRecordAudio] = status
        call.resolve(result)
    }

    @objc override public func requestPermissions(_ call: CAPPluginCall) {
        guard let _ = Bundle.main.object(forInfoDictionaryKey: "NSMicrophoneUsageDescription") as? String else {
            call.reject(CustomError.privacyDescriptionsMissing.localizedDescription)
            return
        }

        AVAudioSession.sharedInstance().requestRecordPermission { _ in
            self.checkPermissions(call)
        }
    }

    public func notifyRecordingErrorListeners(event: RecordingErrorEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(eventRecordingError, data: event)
        }
    }

    public func notifyRecordingPausedListeners() {
        notifyListeners(eventRecordingPaused, data: nil)
    }

    public func notifyRecordingResumedListeners() {
        notifyListeners(eventRecordingResumed, data: nil)
    }

    public func notifyRecordingStoppedListeners(event: RecordingStoppedEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(eventRecordingStopped, data: event)
        }
    }

    private func handleRecordAudioPermissionCallback(_ call: CAPPluginCall) {
        if !isRecordAudioPermissionGranted() {
            rejectCall(call, CustomError.recordAudioPermissionDenied)
            return
        }

        switch call.methodName {
        case "cancelRecording":
            cancelRecording(call)
        case "pauseRecording":
            pauseRecording(call)
        case "resumeRecording":
            resumeRecording(call)
        case "startRecording":
            startRecording(call)
        case "stopRecording":
            stopRecording(call)
        default:
            break
        }
    }

    private func isRecordAudioPermissionGranted() -> Bool {
        return AVAudioSession.sharedInstance().recordPermission == .granted
    }

    private func requestPermission(_ call: CAPPluginCall) {
        requestRecordAudioPermission(call)
    }

    private func requestRecordAudioPermission(_ call: CAPPluginCall) {
        guard let _ = Bundle.main.object(forInfoDictionaryKey: "NSMicrophoneUsageDescription") as? String else {
            call.reject(CustomError.privacyDescriptionsMissing.localizedDescription)
            return
        }

        AVAudioSession.sharedInstance().requestRecordPermission { _ in
            self.handleRecordAudioPermissionCallback(call)
        }
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", AudioRecorderPlugin.tag, "] ", error)
        call.reject(error.localizedDescription)
    }

    private func resolveCall(_ call: CAPPluginCall) {
        call.resolve()
    }

    private func resolveCall(_ call: CAPPluginCall, _ result: Result?) {
        if let result = result?.toJSObject() as? JSObject {
            call.resolve(result)
        } else {
            call.resolve()
        }
    }
}
