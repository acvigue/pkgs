import Foundation
import Capacitor

@objc(OauthPlugin)
public class OauthPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "OauthPlugin"
    public let jsName = "Oauth"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "authorize", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "decodeIdToken", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getAccessTokenExpirationDate", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "handleRedirectCallback", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isAccessTokenAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isAccessTokenExpired", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isRefreshTokenAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "login", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "logout", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "refreshToken", returnType: CAPPluginReturnPromise)
    ]

    public let tag = "Oauth"

    private var implementation: Oauth?

    override public func load() {
        implementation = Oauth(self)
        NotificationCenter.default.addObserver(self, selector: #selector(handleOpenUrl(_:)), name: .capacitorOpenURL, object: nil)
    }

    deinit {
        NotificationCenter.default.removeObserver(self)
    }

    @objc private func handleOpenUrl(_ notification: NSNotification) {
        guard let object = notification.object as? [String: Any],
              let url = object["url"] as? URL else {
            return
        }
        let _ = implementation?.resumeExternalUserAgentFlow(with: url)
    }

    @objc func authorize(_ call: CAPPluginCall) {
        do {
            let options = try AuthorizeOptions(call)
            implementation?.authorize(options) { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call, result)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func decodeIdToken(_ call: CAPPluginCall) {
        do {
            let options = try DecodeIdTokenOptions(call)
            let result = try implementation?.decodeIdToken(options)
            resolveCall(call, result)
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func getAccessTokenExpirationDate(_ call: CAPPluginCall) {
        let options = GetAccessTokenExpirationDateOptions(call)
        let result = implementation?.getAccessTokenExpirationDate(options)
        resolveCall(call, result)
    }

    @objc func handleRedirectCallback(_ call: CAPPluginCall) {
        rejectCallAsUnimplemented(call)
    }

    @objc func isAccessTokenAvailable(_ call: CAPPluginCall) {
        let options = IsAccessTokenAvailableOptions(call)
        let result = implementation?.isAccessTokenAvailable(options)
        resolveCall(call, result)
    }

    @objc func isAccessTokenExpired(_ call: CAPPluginCall) {
        let options = IsAccessTokenExpiredOptions(call)
        let result = implementation?.isAccessTokenExpired(options)
        resolveCall(call, result)
    }

    @objc func isRefreshTokenAvailable(_ call: CAPPluginCall) {
        let options = IsRefreshTokenAvailableOptions(call)
        let result = implementation?.isRefreshTokenAvailable(options)
        resolveCall(call, result)
    }

    @objc func login(_ call: CAPPluginCall) {
        do {
            let options = try LoginOptions(call)
            implementation?.login(options) { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call, result)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func logout(_ call: CAPPluginCall) {
        do {
            let options = try LogoutOptions(call)
            implementation?.logout(options) { error in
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

    @objc func refreshToken(_ call: CAPPluginCall) {
        do {
            let options = try RefreshTokenOptions(call)
            implementation?.refreshToken(options) { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call, result)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", self.tag, "] ", error)
        if let error = error as? CustomError {
            call.reject(error.localizedDescription, error.code)
        } else {
            call.reject(error.localizedDescription)
        }
    }

    private func rejectCallAsUnimplemented(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on this platform.")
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
