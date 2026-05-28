import { WebPlugin } from '@capacitor/core';
import type { GetSessionResult, GetViewResult, GrafanaFaroPlugin, InitializeOptions, PushErrorOptions, PushEventOptions, PushLogOptions, PushMeasurementOptions, SetSessionOptions, SetUserOptions, SetViewOptions } from './definitions';
export declare class GrafanaFaroWeb extends WebPlugin implements GrafanaFaroPlugin {
    private faro?;
    getSession(): Promise<GetSessionResult>;
    getView(): Promise<GetViewResult>;
    initialize(options: InitializeOptions): Promise<void>;
    pause(): Promise<void>;
    pushError(options: PushErrorOptions): Promise<void>;
    pushEvent(options: PushEventOptions): Promise<void>;
    pushLog(options: PushLogOptions): Promise<void>;
    pushMeasurement(options: PushMeasurementOptions): Promise<void>;
    resetSession(): Promise<void>;
    resetUser(): Promise<void>;
    setSession(options: SetSessionOptions): Promise<void>;
    setUser(options: SetUserOptions): Promise<void>;
    setView(options: SetViewOptions): Promise<void>;
    unpause(): Promise<void>;
    private buildInstrumentations;
    private buildSyntheticError;
    private mapStackFrames;
    private requireFaro;
}
