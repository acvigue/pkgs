import Capacitor

@objc public class PurchaseProductOptions: NSObject {
    let productId: String
    let planType: String?

    init(_ call: CAPPluginCall) throws {
        self.productId = try PurchaseProductOptions.getProductIdFromCall(call)
        self.planType = call.getString("planType")
    }

    private static func getProductIdFromCall(_ call: CAPPluginCall) throws -> String {
        guard let productId = call.getString("productId") else {
            throw CustomError.productIdMissing
        }
        return productId
    }
}
