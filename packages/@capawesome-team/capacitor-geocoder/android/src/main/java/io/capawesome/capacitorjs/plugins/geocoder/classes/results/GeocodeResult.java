package io.capawesome.capacitorjs.plugins.geocoder.classes.results;

import android.location.Address;
import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.geocoder.classes.interfaces.Result;
import java.util.List;

public class GeocodeResult implements Result {

    @NonNull
    private final List<Address> addresses;

    public GeocodeResult(@NonNull List<Address> addresses) {
        this.addresses = addresses;
    }

    @Override
    public JSObject toJSObject() {
        Address address = addresses.get(0);
        JSObject value = new JSObject();

        value.put("latitude", address.getLatitude());
        value.put("longitude", address.getLongitude());
        return value;
    }
}
