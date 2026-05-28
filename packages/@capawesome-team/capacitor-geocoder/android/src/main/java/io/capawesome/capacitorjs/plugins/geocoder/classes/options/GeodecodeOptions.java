package io.capawesome.capacitorjs.plugins.geocoder.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.geocoder.GeocoderPlugin;

public class GeodecodeOptions {

    @NonNull
    public final Double latitude;

    @NonNull
    public final Integer limit;

    @NonNull
    public final Double longitude;

    public GeodecodeOptions(@NonNull PluginCall call) throws Exception {
        this.latitude = getLatitudeFromCall(call);
        this.limit = getLimitFromCall(call);
        this.longitude = getLongitudeFromCall(call);
    }

    @NonNull
    private static Double getLatitudeFromCall(@NonNull PluginCall call) throws Exception {
        Double latitude = call.getDouble("latitude");
        if (latitude == null) {
            throw new Exception(GeocoderPlugin.ERROR_LATITUDE_MISSING);
        }
        return latitude;
    }

    @NonNull
    private static Integer getLimitFromCall(@NonNull PluginCall call) {
        Integer limit = call.getInt("limit");
        if (limit == null) {
            return 5;
        }
        return limit;
    }

    @NonNull
    private static Double getLongitudeFromCall(@NonNull PluginCall call) throws Exception {
        Double longitude = call.getDouble("longitude");
        if (longitude == null) {
            throw new Exception(GeocoderPlugin.ERROR_LONGITUDE_MISSING);
        }
        return longitude;
    }
}
