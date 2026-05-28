import Foundation
import StoreKit
import Capacitor

@objc public class Purchases: NSObject {
    private let plugin: PurchasesPlugin

    init(plugin: PurchasesPlugin) {
        self.plugin = plugin
        super.init()
    }

    @objc public func finishTransaction(_ options: FinishTransactionOptions, completion: @escaping (_ error: Error?) -> Void) {
        Task {
            // Fetch all transactions and not just unfinished ones because for some reason
            // not all transactions are marked as unfinished immediately after purchase.
            let transactions = await getAllTransactions()
            if let transaction = transactions.first(where: { String($0.id) == options.transactionId }) {
                await transaction.finish()
                completion(nil)
            } else {
                completion(CustomError.transactionNotFound)
            }
        }
    }

    @objc public func getAllTransactions(completion: @escaping (_ result: GetAllTransactionsResult) -> Void) {
        Task {
            var transactions: [Transaction] = []
            for await verificationResult in StoreKit.Transaction.all {
                transactions.append(Transaction(verificationResult: verificationResult))
            }
            completion(GetAllTransactionsResult(transactions: transactions))
        }
    }

    @objc public func getCurrentTransactions(completion: @escaping (_ result: GetCurrentTransactionsResult) -> Void) {
        Task {
            var transactions: [Transaction] = []
            for await verificationResult in StoreKit.Transaction.currentEntitlements {
                transactions.append(Transaction(verificationResult: verificationResult))
            }
            completion(GetCurrentTransactionsResult(transactions: transactions))
        }
    }

    @objc public func getUnfinishedTransactions(completion: @escaping (_ result: GetUnfinishedTransactionsResult) -> Void) {
        Task {
            var transactions: [Transaction] = []
            for await verificationResult in StoreKit.Transaction.unfinished {
                transactions.append(Transaction(verificationResult: verificationResult))
            }
            completion(GetUnfinishedTransactionsResult(transactions: transactions))
        }
    }

    @objc public func isAvailable(completion: @escaping (_ result: IsAvailableResult) -> Void) {
        completion(IsAvailableResult(isAvailable: true))
    }

    @objc public func getProductById(_ options: GetProductByIdOptions, completion: @escaping (_ result: GetProductByIdResult?, _ error: Error?) -> Void) {
        Task {
            let storeKitProduct = await getProductById(options.productId)
            guard let storeKitProduct = storeKitProduct else {
                completion(nil, CustomError.productNotFound)
                return
            }
            let product = Product(product: storeKitProduct)
            let result = GetProductByIdResult(product: product)
            completion(result, nil)
        }
    }

    @objc public func getProductsByIds(_ options: GetProductsByIdsOptions, completion: @escaping (_ result: GetProductsByIdsResult?, _ error: Error?) -> Void) {
        Task {
            let storeKitProducts = try? await StoreKit.Product.products(for: options.productIds)
            var products: [Product] = []
            if let storeKitProducts = storeKitProducts {
                for storeKitProduct in storeKitProducts {
                    products.append(Product(product: storeKitProduct))
                }
            }
            let result = GetProductsByIdsResult(products: products)
            completion(result, nil)
        }
    }

    @objc public func isIntroOfferAvailableForProduct(_ options: IsIntroOfferAvailableForProductOptions, completion: @escaping (_ result: IsIntroOfferAvailableForProductResult?, _ error: Error?) -> Void) {
        Task {
            let storeKitProduct = await getProductById(options.productId)
            guard let storeKitProduct = storeKitProduct else {
                completion(nil, CustomError.productNotFound)
                return
            }
            guard let subscription = storeKitProduct.subscription else {
                completion(nil, CustomError.productNotASubscription)
                return
            }
            let isIntroOfferAvailable = await subscription.isEligibleForIntroOffer
            let result = IsIntroOfferAvailableForProductResult(isIntroOfferAvailable: isIntroOfferAvailable)
            completion(result, nil)
        }
    }

    @objc public func purchaseProduct(_ options: PurchaseProductOptions, completion: @escaping (_ result: PurchaseProductResult?, _ error: Error?) -> Void) {
        Task {
            do {
                let product = await getProductById(options.productId)
                guard let product = product else {
                    completion(nil, CustomError.productNotFound)
                    return
                }
                var purchaseOptions: Set<StoreKit.Product.PurchaseOption> = []
                if let planType = options.planType {
                    #if compiler(>=6.3)
                    if #available(iOS 26.4, macOS 26.4, tvOS 26.4, watchOS 26.4, visionOS 26.4, *),
                       let billingPlanType = BillingPlanTypeMapper.fromString(planType) {
                        purchaseOptions.insert(.billingPlanType(billingPlanType))
                    } else {
                        completion(nil, CustomError.invalidPlanType)
                        return
                    }
                    #else
                    _ = planType
                    completion(nil, CustomError.invalidPlanType)
                    return
                    #endif
                }
                let purchaseResult = try await product.purchase(options: purchaseOptions)
                switch purchaseResult {
                case .success(let verificationResult):
                    let result = PurchaseProductResult(transaction: Transaction(verificationResult: verificationResult))
                    completion(result, nil)
                case .pending:
                    completion(nil, CustomError.pending)
                case .userCancelled:
                    completion(nil, CustomError.userCanceled)
                @unknown default:
                    completion(nil, CustomError.unknown)
                }
            } catch {
                completion(nil, error)
            }
        }
    }

    @objc public func syncTransactions(completion: @escaping (_ error: Error?) -> Void) {
        Task {
            do {
                try await AppStore.sync()
                completion(nil)
            } catch {
                completion(error)
            }
        }
    }

    private func getProductById(_ productId: String) async -> StoreKit.Product? {
        let products = try? await StoreKit.Product.products(for: [productId])
        return products?.first
    }

    private func getAllTransactions() async -> [StoreKit.Transaction] {
        var currentTransactions: [StoreKit.Transaction] = []
        for await verificationResult in StoreKit.Transaction.all {
            let transaction = PurchasesHelper.getTransaction(from: verificationResult)
            currentTransactions.append(transaction)
        }
        return currentTransactions
    }

    private func getCurrentTransactions() async -> [StoreKit.Transaction] {
        var currentTransactions: [StoreKit.Transaction] = []
        for await verificationResult in StoreKit.Transaction.currentEntitlements {
            let transaction = PurchasesHelper.getTransaction(from: verificationResult)
            currentTransactions.append(transaction)
        }
        return currentTransactions
    }

    private func getUnfinishedTransactions() async -> [StoreKit.Transaction] {
        var unfinishedTransactions: [StoreKit.Transaction] = []
        for await verificationResult in StoreKit.Transaction.unfinished {
            let transaction = PurchasesHelper.getTransaction(from: verificationResult)
            unfinishedTransactions.append(transaction)
        }
        return unfinishedTransactions
    }
}
