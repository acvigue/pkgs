import AppAuth
import AuthenticationServices
import Foundation
import UIKit

/**
 * An `OIDExternalUserAgent` that presents the authorization request in an
 * `ASWebAuthenticationSession` configured with an HTTPS callback
 * (`ASWebAuthenticationSession.Callback.https`), so that universal-link style
 * redirect URLs (e.g. `https://app.example.com/login/callback`) complete the
 * session in place of a custom URL scheme.
 *
 * The callback host must be registered as a `webcredentials` associated
 * domain of the app, and its AASA file must list the app ID under
 * `webcredentials.apps`. AppAuth's own `OIDExternalUserAgentIOS` only supports
 * custom-scheme callbacks: it passes the redirect URL's scheme to the legacy
 * `ASWebAuthenticationSession(url:callbackURLScheme:)` initializer, which
 * never matches an HTTPS navigation, leaving the flow stuck on the callback
 * page.
 */
@available(iOS 17.4, *)
class HttpsExternalUserAgent: NSObject, OIDExternalUserAgent {

    private let presentingViewController: UIViewController
    private let prefersEphemeralSession: Bool
    private let callbackHost: String
    private let callbackPath: String

    private var webAuthenticationSession: ASWebAuthenticationSession?
    private var externalUserAgentFlowInProgress = false
    private weak var session: OIDExternalUserAgentSession?

    init(
        presentingViewController: UIViewController,
        prefersEphemeralSession: Bool,
        callbackHost: String,
        callbackPath: String
    ) {
        self.presentingViewController = presentingViewController
        self.prefersEphemeralSession = prefersEphemeralSession
        self.callbackHost = callbackHost
        self.callbackPath = callbackPath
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

        let webSession = ASWebAuthenticationSession(
            url: requestUrl,
            callback: .https(host: callbackHost, path: callbackPath)
        ) { [weak self] callbackUrl, error in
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
        webSession.presentationContextProvider = self
        webSession.prefersEphemeralWebBrowserSession = prefersEphemeralSession
        webAuthenticationSession = webSession
        return webSession.start()
    }

    public func dismiss(animated: Bool, completion: @escaping () -> Void) {
        if !externalUserAgentFlowInProgress {
            completion()
            return
        }
        webAuthenticationSession?.cancel()
        webAuthenticationSession = nil
        externalUserAgentFlowInProgress = false
        session = nil
        completion()
    }
}

@available(iOS 17.4, *)
extension HttpsExternalUserAgent: ASWebAuthenticationPresentationContextProviding {

    public func presentationAnchor(for session: ASWebAuthenticationSession) -> ASPresentationAnchor {
        return presentingViewController.view.window ?? ASPresentationAnchor()
    }
}
