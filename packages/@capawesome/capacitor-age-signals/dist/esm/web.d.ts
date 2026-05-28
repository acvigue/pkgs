import { WebPlugin } from '@capacitor/core';
import type { AgeSignalsPlugin, CheckAgeSignalsOptions, CheckAgeSignalsResult, CheckEligibilityResult, SetNextAgeSignalsExceptionOptions, SetNextAgeSignalsResultOptions, SetUseFakeManagerOptions } from './definitions';
export declare class AgeSignalsWeb extends WebPlugin implements AgeSignalsPlugin {
    checkAgeSignals(_options: CheckAgeSignalsOptions): Promise<CheckAgeSignalsResult>;
    checkEligibility(): Promise<CheckEligibilityResult>;
    setUseFakeManager(_options: SetUseFakeManagerOptions): Promise<void>;
    setNextAgeSignalsResult(_options: SetNextAgeSignalsResultOptions): Promise<void>;
    setNextAgeSignalsException(_options: SetNextAgeSignalsExceptionOptions): Promise<void>;
}
