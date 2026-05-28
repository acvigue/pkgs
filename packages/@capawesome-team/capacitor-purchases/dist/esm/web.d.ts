import { WebPlugin } from '@capacitor/core';
import type { FinishTransactionOptions, GetCurrentTransactionsResult, GetProductByIdOptions, GetProductByIdResult, GetProductsByIdsOptions, GetProductsByIdsResult, GetUnfinishedTransactionsResult, IsAvailableResult, IsIntroOfferAvailableForProductOptions, IsIntroOfferAvailableForProductResult, PurchaseProductOptions, PurchaseProductResult, PurchasesPlugin } from './definitions';
export declare class PurchasesWeb extends WebPlugin implements PurchasesPlugin {
    finishTransaction(_options: FinishTransactionOptions): Promise<void>;
    getAllTransactions(): Promise<GetCurrentTransactionsResult>;
    getCurrentTransactions(): Promise<GetCurrentTransactionsResult>;
    getProductById(_options: GetProductByIdOptions): Promise<GetProductByIdResult>;
    getProductsByIds(_options: GetProductsByIdsOptions): Promise<GetProductsByIdsResult>;
    getUnfinishedTransactions(): Promise<GetUnfinishedTransactionsResult>;
    isAvailable(): Promise<IsAvailableResult>;
    isIntroOfferAvailableForProduct(_options: IsIntroOfferAvailableForProductOptions): Promise<IsIntroOfferAvailableForProductResult>;
    purchaseProduct(_options: PurchaseProductOptions): Promise<PurchaseProductResult>;
    syncTransactions(): Promise<void>;
    private createUnimplementedError;
}
