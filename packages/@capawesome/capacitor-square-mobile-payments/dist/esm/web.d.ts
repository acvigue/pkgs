import { WebPlugin } from '@capacitor/core';
import type { AuthorizeOptions, ForgetReaderOptions, GetAvailableCardInputMethodsResult, GetReadersResult, GetSettingsResult, InitializeOptions, IsAppleAccountLinkedResult, IsAuthorizedResult, IsDeviceCapableResult, IsPairingInProgressResult, PermissionStatus, RetryConnectionOptions, SquareMobilePaymentsPlugin, StartPaymentOptions } from './definitions';
export declare class SquareMobilePaymentsWeb extends WebPlugin implements SquareMobilePaymentsPlugin {
    initialize(_options: InitializeOptions): Promise<void>;
    authorize(_options: AuthorizeOptions): Promise<void>;
    isAuthorized(): Promise<IsAuthorizedResult>;
    deauthorize(): Promise<void>;
    showSettings(): Promise<void>;
    showMockReader(): Promise<void>;
    hideMockReader(): Promise<void>;
    getSettings(): Promise<GetSettingsResult>;
    startPairing(): Promise<void>;
    stopPairing(): Promise<void>;
    isPairingInProgress(): Promise<IsPairingInProgressResult>;
    getReaders(): Promise<GetReadersResult>;
    forgetReader(_options: ForgetReaderOptions): Promise<void>;
    retryConnection(_options: RetryConnectionOptions): Promise<void>;
    startPayment(_options: StartPaymentOptions): Promise<void>;
    cancelPayment(): Promise<void>;
    getAvailableCardInputMethods(): Promise<GetAvailableCardInputMethodsResult>;
    linkAppleAccount(): Promise<void>;
    relinkAppleAccount(): Promise<void>;
    isAppleAccountLinked(): Promise<IsAppleAccountLinkedResult>;
    isDeviceCapable(): Promise<IsDeviceCapableResult>;
    checkPermissions(): Promise<PermissionStatus>;
    requestPermissions(): Promise<PermissionStatus>;
}
