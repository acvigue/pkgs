import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(SpeechSynthesisPlugin)
public class SpeechSynthesisPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "SpeechSynthesisPlugin"
    public let jsName = "SpeechSynthesis"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "activateAudioSession", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "cancel", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "deactivateAudioSession", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getLanguages", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getVoices", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "initialize", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isSpeaking", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isLanguageAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isVoiceAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "pause", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "resume", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "speak", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "synthesizeToFile", returnType: CAPPluginReturnPromise)
    ]
    public static let eventBoundary = "boundary"
    public static let eventEnd = "end"
    public static let eventError = "error"
    public static let eventStart = "start"
    public static let tag = "SpeechSynthesisPlugin"

    private var implementation: SpeechSynthesis?

    override public func load() {
        self.implementation = SpeechSynthesis(plugin: self)
    }

    @objc func activateAudioSession(_ call: CAPPluginCall) {
        do {
            let options = try ActivateAudioSessionOptions(call: call)

            implementation?.activateAudioSession(options, completion: { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            })
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func cancel(_ call: CAPPluginCall) {
        if let implementation = implementation, !implementation.isInitialized() {
            handleSynthesizerInitialization(call)
            return
        }

        implementation?.cancel(completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func deactivateAudioSession(_ call: CAPPluginCall) {
        implementation?.deactivateAudioSession(completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func getLanguages(_ call: CAPPluginCall) {
        implementation?.getLanguages(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func getVoices(_ call: CAPPluginCall) {
        implementation?.getVoices(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func initialize(_ call: CAPPluginCall) {
        implementation?.initialize(completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func isAvailable(_ call: CAPPluginCall) {
        implementation?.isAvailable(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func isSpeaking(_ call: CAPPluginCall) {
        if let implementation = implementation, !implementation.isInitialized() {
            handleSynthesizerInitialization(call)
            return
        }

        implementation?.isSpeaking(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func isLanguageAvailable(_ call: CAPPluginCall) {
        do {
            let options = try IsLanguageAvailableOptions(call: call)

            implementation?.isLanguageAvailable(options, completion: { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            })
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func isVoiceAvailable(_ call: CAPPluginCall) {
        do {
            let options = try IsVoiceAvailableOptions(call: call)

            implementation?.isVoiceAvailable(options, completion: { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            })
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func pause(_ call: CAPPluginCall) {
        do {
            if let implementation = implementation, !implementation.isInitialized() {
                handleSynthesizerInitialization(call)
                return
            }

            implementation?.pause { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func resume(_ call: CAPPluginCall) {
        do {
            if let implementation = implementation, !implementation.isInitialized() {
                handleSynthesizerInitialization(call)
                return
            }

            implementation?.resume { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func speak(_ call: CAPPluginCall) {
        do {
            if let implementation = implementation, !implementation.isInitialized() {
                handleSynthesizerInitialization(call)
                return
            }

            let options = try SpeakOptions(call)

            implementation?.speak(options, completion: { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            })
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func synthesizeToFile(_ call: CAPPluginCall) {
        do {
            if let implementation = implementation, !implementation.isInitialized() {
                handleSynthesizerInitialization(call)
                return
            }

            let options = try SynthesizeToFileOptions(call)

            implementation?.synthesizeToFile(options, completion: { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            })
        } catch {
            self.rejectCall(call, error)
        }
    }

    func notifyBoundaryListeners(_ event: BoundaryEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(SpeechSynthesisPlugin.eventBoundary, data: event)
        }
    }

    func notifyEndListeners(_ event: EndEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(SpeechSynthesisPlugin.eventEnd, data: event)
        }
    }

    func notifyErrorListeners(_ event: ErrorEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(SpeechSynthesisPlugin.eventError, data: event)
        }
    }

    func notifyStartListeners(_ event: StartEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(SpeechSynthesisPlugin.eventStart, data: event)
        }
    }

    private func handleSynthesizerInitialization(_ call: CAPPluginCall) {
        implementation?.initialize { error in
            if let error = error {
                self.rejectCall(call, error)
                return
            }

            switch call.methodName {
            case "cancel":
                self.cancel(call)
            case "isSpeaking":
                self.isSpeaking(call)
            case "pause":
                self.pause(call)
            case "resume":
                self.resume(call)
            case "speak":
                self.speak(call)
            case "synthesizeToFile":
                self.synthesizeToFile(call)
            default:
                self.rejectCall(call, CustomError.initializationFailed)
            }
        }
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", SpeechSynthesisPlugin.tag, "] ", error)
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
