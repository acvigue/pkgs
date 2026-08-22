import AppAuth
import AuthenticationServices
import Foundation
import UIKit

/**
 * An `OIDExternalUserAgent` that always presents the request in an
 * `ASWebAuthenticationSession`, and fails cleanly when it cannot.
 *
 * AppAuth's own `OIDExternalUserAgentIOS` silently falls back to the system
 * browser (`UIApplication.open`) whenever `ASWebAuthenticationSession.start()`
 * returns false — no anchor window, Guided Access enabled, or another session
 * already up. That is worse than an error in two ways: the user is thrown out
 * of the app into Safari, and Safari does not *consume* the callback the way
 * `ASWebAuthenticationSession` does. Every navigation to the redirect scheme is
 * instead delivered to the app as its own `application(_:open:options:)`, so a
 * redirect chain that touches the scheme more than once re-enters an AppAuth
 * session that has already finished — which raises
 * `OIDOAuthExceptionInvalidAuthorizationFlow`, an NSException, and terminates
 * the app.
 *
 * Returning false from `present` instead lets AppAuth finish the flow with
 * `OIDErrorCodeSafariOpenError`, which the plugin surfaces as a rejected call.
 *
 * HTTPS (universal-link style) callbacks are supported via the iOS 17.4+
 * `ASWebAuthenticationSession.Callback.https` API; the callback host must be a
 * `webcredentials` associated domain of the app, and its AASA file must list
 * the app ID under `webcredentials.apps`. AppAuth only ever passes the redirect
 * URL's scheme to the legacy `ASWebAuthenticationSession(url:callbackURLScheme:)`
 * initializer, which never matches an HTTPS navigation and leaves the flow
 * stuck on the callback page.
 */
class WebAuthenticationUserAgent: NSObject, OIDExternalUserAgent {

    enum Callback {
        /// A custom URL scheme, e.g. `com.example.app` for `com.example.app://oauth/callback`.
        case scheme(String)
        /// A universal-link style callback. Requires iOS 17.4 or later.
        case https(host: String, path: String)
    }

    private let presentingViewController: UIViewController
    private let prefersEphemeralSession: Bool
    private let callback: Callback

    private var webAuthenticationSession: ASWebAuthenticationSession?
    private var externalUserAgentFlowInProgress = false
    private weak var session: OIDExternalUserAgentSession?

    init(
        presentingViewController: UIViewController,
        prefersEphemeralSession: Bool,
        callback: Callback
    ) {
        self.presentingViewController = presentingViewController
        self.prefersEphemeralSession = prefersEphemeralSession
        self.callback = callback
        super.init()
    }

    public func present(_ request: OIDExternalUserAgentRequest, session: OIDExternalUserAgentSession) -> Bool {
        if externalUserAgentFlowInProgress {
            return false
        }
        guard let requestUrl = request.externalUserAgentRequestURL() else {
            return false
        }
        externalUserAgentFlowInProgress = true
        self.session = session

        guard let webSession = makeWebAuthenticationSession(url: requestUrl), webSession.start() else {
            cleanUp()
            return false
        }
        webAuthenticationSession = webSession
        return true
    }

    public func dismiss(animated: Bool, completion: @escaping () -> Void) {
        if !externalUserAgentFlowInProgress {
            completion()
            return
        }
        webAuthenticationSession?.cancel()
        cleanUp()
        completion()
    }

    private func makeWebAuthenticationSession(url: URL) -> ASWebAuthenticationSession? {
        let completionHandler: (URL?, Error?) -> Void = { [weak self] callbackUrl, error in
            guard let self = self else {
                return
            }
            self.webAuthenticationSession = nil
            if let callbackUrl = callbackUrl {
                _ = self.session?.resumeExternalUserAgentFlow(with: callbackUrl)
            } else {
                let oidError = OIDErrorUtilities.error(
                    with: .userCanceledAuthorizationFlow,
                    underlyingError: error,
                    description: nil
                )
                self.session?.failExternalUserAgentFlowWithError(oidError)
            }
        }

        let webSession: ASWebAuthenticationSession
        switch callback {
        case let .scheme(scheme):
            webSession = ASWebAuthenticationSession(
                url: url,
                callbackURLScheme: scheme,
                completionHandler: completionHandler
            )
        case let .https(host, path):
            guard #available(iOS 17.4, *) else {
                return nil
            }
            webSession = ASWebAuthenticationSession(
                url: url,
                callback: .https(host: host, path: path),
                completionHandler: completionHandler
            )
        }
        webSession.presentationContextProvider = self
        webSession.prefersEphemeralWebBrowserSession = prefersEphemeralSession
        return webSession
    }

    private func cleanUp() {
        webAuthenticationSession = nil
        externalUserAgentFlowInProgress = false
        session = nil
    }
}

extension WebAuthenticationUserAgent: ASWebAuthenticationPresentationContextProviding {

    public func presentationAnchor(for session: ASWebAuthenticationSession) -> ASPresentationAnchor {
        return PresentationAnchor.resolve(for: presentingViewController)
    }
}
