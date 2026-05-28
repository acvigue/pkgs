package io.capawesome.capacitorjs.plugins.bluetoothle.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.bluetoothle.BluetoothLowEnergyPlugin;
import io.capawesome.capacitorjs.plugins.bluetoothle.classes.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class StartAdvertisingOptions {

    @Nullable
    private final Map<Integer, byte[]> manufacturerData;

    @NonNull
    private final List<Service> services;

    public StartAdvertisingOptions(@NonNull PluginCall call) throws Exception {
        this.manufacturerData = getManufacturerDataFromPluginCall(call);
        this.services = getServicesFromPluginCall(call);
    }

    @Nullable
    public Map<Integer, byte[]> getManufacturerData() {
        return manufacturerData;
    }

    @NonNull
    public List<Service> getServices() {
        return services;
    }

    @NonNull
    private List<Service> getServicesFromPluginCall(PluginCall call) throws Exception {
        List<JSObject> valueAsList = new ArrayList<>();
        try {
            JSArray valueAsJSArray = call.getArray("services");
            for (int i = 0; i < valueAsJSArray.length(); i++) {
                JSONObject value = valueAsJSArray.getJSONObject(i);
                valueAsList.add(JSObject.fromJSONObject(value));
            }
        } catch (JSONException e) {
            throw new Exception(BluetoothLowEnergyPlugin.ERROR_SERVICES_INVALID);
        }
        ArrayList<Service> services = new ArrayList<>();
        for (JSONObject value : valueAsList) {
            Service service = Service.fromJSONObject(value);
            services.add(service);
        }
        return services;
    }

    @Nullable
    private Map<Integer, byte[]> getManufacturerDataFromPluginCall(@NonNull PluginCall call) throws Exception {
        JSObject manufacturerDataObject = call.getObject("manufacturerData");
        if (manufacturerDataObject == null) {
            return null;
        }
        try {
            Map<Integer, byte[]> manufacturerDataMap = new HashMap<>();
            for (java.util.Iterator<String> it = manufacturerDataObject.keys(); it.hasNext();) {
                String key = it.next();
                int manufacturerId = Integer.parseInt(key);
                JSONArray dataArray = manufacturerDataObject.getJSONArray(key);
                if (dataArray != null) {
                    byte[] data = new byte[dataArray.length()];
                    for (int i = 0; i < dataArray.length(); i++) {
                        int value = dataArray.getInt(i);
                        data[i] = (byte) value;
                    }
                    manufacturerDataMap.put(manufacturerId, data);
                }
            }
            return manufacturerDataMap;
        } catch (Exception e) {
            throw new Exception(BluetoothLowEnergyPlugin.ERROR_MANUFACTURER_DATA_INVALID);
        }
    }
}
