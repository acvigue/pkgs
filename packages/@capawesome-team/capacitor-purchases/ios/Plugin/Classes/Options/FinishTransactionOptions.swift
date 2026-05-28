import Capacitor

@objc public class FinishTransactionOptions: NSObject {
    let transactionId: String

    init(_ call: CAPPluginCall) throws {
        self.transactionId = try FinishTransactionOptions.getTransactionIdFromCall(call)
    }

    private static func getTransactionIdFromCall(_ call: CAPPluginCall) throws -> String {
        guard let transactionId = call.getString("transactionId") else {
            throw CustomError.transactionIdMissing
        }
        return transactionId
    }
}
