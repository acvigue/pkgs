import { WebPlugin } from '@capacitor/core';
import type { RealtimeKitPlugin, StartMeetingOptions } from './definitions';
export declare class RealtimeKitWeb extends WebPlugin implements RealtimeKitPlugin {
    initialize(): Promise<void>;
    startMeeting(_options: StartMeetingOptions): Promise<void>;
    private createUnimplementedException;
}
