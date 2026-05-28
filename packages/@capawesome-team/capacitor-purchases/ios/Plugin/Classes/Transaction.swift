import Foundation
import Capacitor
import StoreKit

@objc public class Transaction: NSObject {
    let transaction: StoreKit.Transaction
    let productId: String?
    let verificationResult: VerificationResult<StoreKit.Transaction>

    init(verificationResult: VerificationResult<StoreKit.Transaction>) {
        self.transaction = PurchasesHelper.getTransaction(from: verificationResult)
        self.productId = transaction.productID
        self.verificationResult = verificationResult
    }

    public func toJSObject() -> JSObject {
        var result = JSObject()
        result["id"] = String(transaction.id)
        result["productId"] = productId
        result["verificationResult"] = verificationResult.jwsRepresentation
        #if compiler(>=6.3)
        if #available(iOS 26.4, macOS 26.4, tvOS 26.4, watchOS 26.4, visionOS 26.4, *) {
            if let planType = transaction.billingPlanType,
               let planTypeString = BillingPlanTypeMapper.toString(planType) {
                result["planType"] = planTypeString
            }
            if let commitmentInfo = transaction.commitmentInfo {
                result["commitmentInfo"] = Transaction.commitmentInfoToJSObject(commitmentInfo)
            }
        }
        #endif
        return result
    }

    #if compiler(>=6.3)
    @available(iOS 26.4, macOS 26.4, tvOS 26.4, watchOS 26.4, visionOS 26.4, *)
    private static func commitmentInfoToJSObject(_ info: StoreKit.Transaction.CommitmentInfo) -> JSObject {
        var result = JSObject()
        result["billingPeriodNumber"] = Int(info.billingPeriodNumber)
        result["totalBillingPeriods"] = Int(info.totalBillingPeriods)
        result["expirationDate"] = ISO8601DateFormatter().string(from: info.expirationDate)
        result["price"] = NSDecimalNumber(decimal: info.price).doubleValue
        return result
    }
    #endif
}
