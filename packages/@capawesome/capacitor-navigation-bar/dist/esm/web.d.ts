import { WebPlugin } from '@capacitor/core';
import type { GetColorResult, GetStyleResult, NavigationBarPlugin, SetColorOptions, SetStyleOptions } from './definitions';
export declare class NavigationBarWeb extends WebPlugin implements NavigationBarPlugin {
    getColor(): Promise<GetColorResult>;
    getStyle(): Promise<GetStyleResult>;
    hide(): Promise<void>;
    setColor(_options: SetColorOptions): Promise<void>;
    setStyle(_options: SetStyleOptions): Promise<void>;
    show(): Promise<void>;
    private createUnimplementedError;
}
