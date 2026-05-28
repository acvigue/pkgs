import Capacitor

@objc class RegisterActionHandlerOptions: NSObject {
    let action: MediaSessionAction

    init(_ call: CAPPluginCall) throws {
        self.action = try RegisterActionHandlerOptions.getActionFromCall(call)
    }

    private static func getActionFromCall(_ call: CAPPluginCall) throws -> MediaSessionAction {
        guard let actionString = call.getString("action") else {
            throw CustomError.actionMissing
        }
        guard let action = MediaSessionAction(rawValue: actionString) else {
            throw CustomError.actionInvalid
        }
        return action
    }
}
