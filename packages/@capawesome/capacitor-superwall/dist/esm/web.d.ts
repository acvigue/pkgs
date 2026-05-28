import { WebPlugin } from '@capacitor/core';
import type { ConfigureOptions, GetIsLoggedInResult, GetPresentationResultOptions, GetPresentationResultResult, GetSubscriptionStatusResult, GetUserIdResult, HandleDeepLinkOptions, IdentifyOptions, RegisterOptions, RegisterResult, SetUserAttributesOptions, SuperwallPlugin } from './definitions';
export declare class SuperwallWeb extends WebPlugin implements SuperwallPlugin {
    configure(_options: ConfigureOptions): Promise<void>;
    register(_options: RegisterOptions): Promise<RegisterResult>;
    getPresentationResult(_options: GetPresentationResultOptions): Promise<GetPresentationResultResult>;
    identify(_options: IdentifyOptions): Promise<void>;
    reset(): Promise<void>;
    getUserId(): Promise<GetUserIdResult>;
    getIsLoggedIn(): Promise<GetIsLoggedInResult>;
    setUserAttributes(_options: SetUserAttributesOptions): Promise<void>;
    handleDeepLink(_options: HandleDeepLinkOptions): Promise<void>;
    getSubscriptionStatus(): Promise<GetSubscriptionStatusResult>;
}
