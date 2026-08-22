import AuthenticationServices
import Foundation
import UIKit

/**
 * Resolves the window `ASWebAuthenticationSession` should be anchored to.
 *
 * `start()` returns false when the anchor is not on screen, and a Capacitor
 * bridge view controller is not always in a window at the moment a call comes
 * in from the web layer — during a webview reload, or while the app is still
 * being brought back to the foreground. Falling back to the active scene's key
 * window keeps the flow inside `ASWebAuthenticationSession` in those cases.
 */
enum PresentationAnchor {

    static func resolve(for viewController: UIViewController?) -> ASPresentationAnchor {
        return viewController?.view.window ?? foregroundKeyWindow() ?? ASPresentationAnchor()
    }

    private static func foregroundKeyWindow() -> UIWindow? {
        let windowScenes = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
        let orderedScenes = windowScenes.filter { $0.activationState == .foregroundActive }
            + windowScenes.filter { $0.activationState != .foregroundActive }
        for scene in orderedScenes {
            if let keyWindow = scene.windows.first(where: { $0.isKeyWindow }) {
                return keyWindow
            }
        }
        return orderedScenes.first?.windows.first
    }
}
