package io.capawesome.capacitorjs.plugins.geocoder.classes.results;

import android.location.Address;
import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.geocoder.classes.interfaces.Result;
import java.util.List;

public class GeodecodeResult implements Result {

    @NonNull
    List<Address> addresses;

    public GeodecodeResult(@NonNull List<Address> addresses) {
        this.addresses = addresses;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        JSArray addressList = new JSArray();
        for (Address address : addresses) {
            addressList.put(toJSAddress(address));
        }
        result.put("addresses", addressList);

        return result;
    }

    private JSObject toJSAddress(Address address) {
        JSObject obj = new JSObject();
        if (address.getAdminArea() != null) {
            obj.put("adminArea", address.getAdminArea());
        }
        if (address.getSubAdminArea() != null) {
            obj.put("subAdminArea", address.getSubAdminArea());
        }
        if (address.getPostalCode() != null) {
            obj.put("postalCode", address.getPostalCode());
        }
        if (address.getCountryName() != null) {
            obj.put("countryName", address.getCountryName());
        }
        if (address.getCountryCode() != null) {
            obj.put("countryCode", address.getCountryCode());
        }
        try {
            if (address.getPhone() != null) {
                obj.put("phoneNumber", address.getPhone());
            }
        } catch (Throwable ignored) {}
        try {
            if (address.getUrl() != null) {
                obj.put("url", address.getUrl());
            }
        } catch (Throwable ignored) {}

        JSArray lines = new JSArray();
        int maxIdx = address.getMaxAddressLineIndex();
        if (maxIdx >= 0) {
            for (int i = 0; i <= maxIdx; i++) {
                String line = address.getAddressLine(i);
                if (line != null && !line.trim().isEmpty()) {
                    // If we only have one address line and it contains commas, split it
                    if (maxIdx == 0 && line.contains(",")) {
                        String[] parts = line.split(",");
                        for (String part : parts) {
                            String trimmedPart = part.trim();
                            if (!trimmedPart.isEmpty()) {
                                lines.put(trimmedPart);
                            }
                        }
                    } else {
                        lines.put(line);
                    }
                }
            }
        }
        if (lines.length() > 0) {
            obj.put("addressLines", lines);
        }

        return obj;
    }
}
