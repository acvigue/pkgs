package io.capawesome.capacitorjs.plugins.geocoder.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.geocoder.GeocoderPlugin;
import java.util.Locale;

public class GeocodeOptions {

    @NonNull
    public final String address;

    @Nullable
    public final Locale locale;

    public GeocodeOptions(@NonNull PluginCall call) throws Exception {
        this.address = getAddressFromCall(call);
        this.locale = getLocaleFromCall(call);
    }

    private static String getAddressFromCall(@NonNull PluginCall call) throws Exception {
        String address = call.getString("address");
        if (address == null) {
            throw new Exception(GeocoderPlugin.ERROR_ADDRESS_MISSING);
        }
        return address;
    }

    @Nullable
    private static Locale getLocaleFromCall(@NonNull PluginCall call) {
        String tag = call.getString("locale");
        if (tag == null) {
            return null;
        }
        return Locale.forLanguageTag(tag);
    }
}
