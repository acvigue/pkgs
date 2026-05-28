import { WebPlugin } from '@capacitor/core';
import type { GeocodeOptions, GeocodeResult, GeocoderPlugin, GeodecodeOptions, GeodecodeResult } from './definitions';
export declare class GeocoderWeb extends WebPlugin implements GeocoderPlugin {
    private static readonly ERROR_NO_RESULTS;
    private static readonly ERROR_WEB_API_KEY_MISSING;
    private static readonly ERROR_WEB_USER_AGENT_MISSING;
    geocode(options: GeocodeOptions): Promise<GeocodeResult>;
    geodecode(options: GeodecodeOptions): Promise<GeodecodeResult>;
    private mapGeocodedToAddress;
    private pickAdminArea;
    private pickSubAdminArea;
    private buildAddressLines;
}
