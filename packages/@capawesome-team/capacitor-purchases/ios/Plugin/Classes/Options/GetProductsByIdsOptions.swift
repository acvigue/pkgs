import Capacitor

@objc public class GetProductsByIdsOptions: NSObject {
    let productIds: [String]

    init(_ call: CAPPluginCall) throws {
        self.productIds = try GetProductsByIdsOptions.getProductIdsFromCall(call)
    }

    private static func getProductIdsFromCall(_ call: CAPPluginCall) throws -> [String] {
        guard let productIds = call.getArray("productIds", String.self) else {
            throw CustomError.productIdsMissing
        }
        if productIds.isEmpty {
            throw CustomError.productIdsMissing
        }
        return productIds
    }
}
