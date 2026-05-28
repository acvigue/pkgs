import Foundation
import MediaPlayer
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(MediaSessionPlugin)
public class MediaSessionPlugin: CAPPlugin, CAPBridgedPlugin {
    public static let tag = "MediaSessionPlugin"

    public let identifier = "MediaSessionPlugin"
    public let jsName = "MediaSession"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "registerActionHandler", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "setCameraActive", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "setMetadata", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "setMicrophoneActive", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "setPlaybackState", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "setPositionState", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "setSeekOffset", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "unregisterActionHandler", returnType: CAPPluginReturnPromise)
    ]

    private static let actionEvent = "action"

    private var implementation: MediaSession?

    override public func load() {
        self.implementation = MediaSession(plugin: self)

    }

    @objc func registerActionHandler(_ call: CAPPluginCall) {
        do {
            let options = try RegisterActionHandlerOptions(call)
            implementation?.registerActionHandler(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func setCameraActive(_ call: CAPPluginCall) {
        rejectCallAsUnimplemented(call)
    }

    @objc func setMetadata(_ call: CAPPluginCall) {
        do {
            let options = try SetMetadataOptions(call)
            implementation?.setMetadata(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func setMicrophoneActive(_ call: CAPPluginCall) {
        rejectCallAsUnimplemented(call)
    }

    @objc func setPlaybackState(_ call: CAPPluginCall) {
        do {
            let options = try SetPlaybackStateOptions(call)
            implementation?.setPlaybackState(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func setPositionState(_ call: CAPPluginCall) {
        do {
            let options = SetPositionStateOptions(call)
            implementation?.setPositionState(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func setSeekOffset(_ call: CAPPluginCall) {
        do {
            let options = try SetSeekOffsetOptions(call)
            implementation?.setSeekOffset(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func unregisterActionHandler(_ call: CAPPluginCall) {
        do {
            let options = try RegisterActionHandlerOptions(call)
            implementation?.unregisterActionHandler(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func handlePlay(_ event: MPRemoteCommandEvent) -> MPRemoteCommandHandlerStatus {
        if let data = ActionEvent(action: MediaSessionAction.Play.rawValue, fastSeek: nil, seekOffset: nil, seekTime: nil).toJSObject() as? JSObject {
            notifyListeners(MediaSessionPlugin.actionEvent, data: data)
        }
        return .success
    }

    @objc func handlePause(_ event: MPRemoteCommandEvent) -> MPRemoteCommandHandlerStatus {
        if let data = ActionEvent(action: MediaSessionAction.Pause.rawValue, fastSeek: nil, seekOffset: nil, seekTime: nil).toJSObject() as? JSObject {
            notifyListeners(MediaSessionPlugin.actionEvent, data: data)
        }
        return .success
    }

    @objc func handleStop(_ event: MPRemoteCommandEvent) -> MPRemoteCommandHandlerStatus {
        if let data = ActionEvent(action: MediaSessionAction.Stop.rawValue, fastSeek: nil, seekOffset: nil, seekTime: nil).toJSObject() as? JSObject {
            notifyListeners(MediaSessionPlugin.actionEvent, data: data)
        }
        return .success
    }

    @objc func handleNext(_ event: MPRemoteCommandEvent) -> MPRemoteCommandHandlerStatus {
        if let data = ActionEvent(action: MediaSessionAction.NextTrack.rawValue, fastSeek: nil, seekOffset: nil, seekTime: nil).toJSObject() as? JSObject {
            notifyListeners(MediaSessionPlugin.actionEvent, data: data)
        }
        return .success
    }

    @objc func handlePrevious(_ event: MPRemoteCommandEvent) -> MPRemoteCommandHandlerStatus {
        if let data = ActionEvent(action: MediaSessionAction.PreviousTrack.rawValue, fastSeek: nil, seekOffset: nil, seekTime: nil).toJSObject() as? JSObject {
            notifyListeners(MediaSessionPlugin.actionEvent, data: data)
        }
        return .success
    }

    @objc func handleSeekTo(_ event: MPRemoteCommandEvent) -> MPRemoteCommandHandlerStatus {
        guard let event = event as? MPChangePlaybackPositionCommandEvent else {
            return .commandFailed
        }
        if let data = ActionEvent(action: MediaSessionAction.SeekTo.rawValue, fastSeek: nil, seekOffset: nil, seekTime: event.positionTime).toJSObject() as? JSObject {
            notifyListeners(MediaSessionPlugin.actionEvent, data: data)
        }
        return .success
    }

    @objc func handleSkipForward(_ event: MPRemoteCommandEvent) -> MPRemoteCommandHandlerStatus {
        guard let event = event as? MPSkipIntervalCommandEvent else {
            return .commandFailed
        }
        if let data = ActionEvent(action: MediaSessionAction.SeekForward.rawValue, fastSeek: nil, seekOffset: event.interval, seekTime: nil).toJSObject() as? JSObject {
            notifyListeners(MediaSessionPlugin.actionEvent, data: data)
        }
        return .success
    }

    @objc func handleSkipBackward(_ event: MPRemoteCommandEvent) -> MPRemoteCommandHandlerStatus {
        guard let event = event as? MPSkipIntervalCommandEvent else {
            return .commandFailed
        }
        if let data = ActionEvent(action: MediaSessionAction.SeekBackward.rawValue, fastSeek: nil, seekOffset: event.interval, seekTime: nil).toJSObject() as? JSObject {
            notifyListeners(MediaSessionPlugin.actionEvent, data: data)
        }
        return .success
    }

    @objc func handleSeekForward(_ event: MPRemoteCommandEvent) -> MPRemoteCommandHandlerStatus {
        guard let event = event as? MPSeekCommandEvent else {
            return .commandFailed
        }
        if let data = ActionEvent(action: MediaSessionAction.SeekForward.rawValue, fastSeek: (event.type == .beginSeeking), seekOffset: nil, seekTime: nil).toJSObject() as? JSObject {
            notifyListeners(MediaSessionPlugin.actionEvent, data: data)
        }
        return .success
    }

    @objc func handleSeekBackward(_ event: MPRemoteCommandEvent) -> MPRemoteCommandHandlerStatus {
        guard let event = event as? MPSeekCommandEvent else {
            return .commandFailed
        }
        if let data = ActionEvent(action: MediaSessionAction.SeekBackward.rawValue, fastSeek: (event.type == .beginSeeking), seekOffset: nil, seekTime: nil).toJSObject() as? JSObject {
            notifyListeners(MediaSessionPlugin.actionEvent, data: data)
        }
        return .success
    }

    private func rejectCallAsUnavailable(_ call: CAPPluginCall) {
        rejectCall(call, CustomError.unavailable)
    }

    private func rejectCallAsUnimplemented(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on this platform.")
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", MediaSessionPlugin.tag, "] ", error)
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
