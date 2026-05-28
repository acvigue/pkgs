import Capacitor

@objc public class IsIntroOfferAvailableForProductOptions: NSObject {
    let productId: String

    init(_ call: CAPPluginCall) throws {
        self.productId = try IsIntroOfferAvailableForProductOptions.getProductIdFromCall(call)
    }

    private static func getProductIdFromCall(_ call: CAPPluginCall) throws -> String {
        guard let productId = call.getString("productId") else {
            throw CustomError.productIdMissing
        }
        return productId
    }
}
