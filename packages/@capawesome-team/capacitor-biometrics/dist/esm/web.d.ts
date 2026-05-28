import { WebPlugin } from '@capacitor/core';
import type { AuthenticateOptions, BiometricsPlugin, GetAuthenticationTypeResult, GetBiometricStrengthLevelResult, GetBiometricTypeResult, HasDeviceCredentialResult, IsAvailableResult, IsEnrolledResult } from './definitions';
export declare class BiometricsWeb extends WebPlugin implements BiometricsPlugin {
    authenticate(_options: AuthenticateOptions): Promise<void>;
    cancelAuthentication(): Promise<void>;
    enroll(): Promise<void>;
    getAuthenticationType(): Promise<GetAuthenticationTypeResult>;
    getBiometricStrengthLevel(): Promise<GetBiometricStrengthLevelResult>;
    getBiometricType(): Promise<GetBiometricTypeResult>;
    hasDeviceCredential(): Promise<HasDeviceCredentialResult>;
    isEnrolled(): Promise<IsEnrolledResult>;
    isAvailable(): Promise<IsAvailableResult>;
    private createUnimplementedError;
}
