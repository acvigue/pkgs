import Foundation
import Capacitor
import StoreKit

public class PurchasesHelper {

    public static func getTransaction(from verificationResult: VerificationResult<StoreKit.Transaction>) -> StoreKit.Transaction {
        switch verificationResult {
        case .verified(let transaction):
            return transaction
        case .unverified(let unverifiedTransaction, _):
            return unverifiedTransaction
        }
    }
}
