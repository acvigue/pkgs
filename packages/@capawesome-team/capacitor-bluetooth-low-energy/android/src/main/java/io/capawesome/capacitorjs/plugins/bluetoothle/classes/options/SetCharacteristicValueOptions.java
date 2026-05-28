package io.capawesome.capacitorjs.plugins.bluetoothle.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.bluetoothle.BluetoothLowEnergyHelper;
import io.capawesome.capacitorjs.plugins.bluetoothle.BluetoothLowEnergyPlugin;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;

public class SetCharacteristicValueOptions {

    @NonNull
    private UUID characteristicId;

    @NonNull
    private UUID serviceId;

    @NonNull
    private byte[] value;

    public SetCharacteristicValueOptions(@NonNull PluginCall call) throws Exception {
        this.characteristicId = getCharacteristicIdFromPluginCall(call);
        this.serviceId = getServiceIdFromPluginCall(call);
        this.value = getValueFromPluginCall(call);
    }

    @NonNull
    public UUID getCharacteristicId() {
        return characteristicId;
    }

    @NonNull
    public UUID getServiceId() {
        return serviceId;
    }

    @NonNull
    public byte[] getValue() {
        return value;
    }

    @NonNull
    private UUID getCharacteristicIdFromPluginCall(PluginCall call) throws Exception {
        String valueAsString = call.getString("characteristicId");
        if (valueAsString == null) {
            throw new Exception(BluetoothLowEnergyPlugin.ERROR_CHARACTERISTIC_ID_MISSING);
        }
        return UUID.fromString(valueAsString);
    }

    @NonNull
    private UUID getServiceIdFromPluginCall(PluginCall call) throws Exception {
        String valueAsString = call.getString("serviceId");
        if (valueAsString == null) {
            throw new Exception(BluetoothLowEnergyPlugin.ERROR_SERVICE_ID_MISSING);
        }
        return UUID.fromString(valueAsString);
    }

    @NonNull
    private byte[] getValueFromPluginCall(PluginCall call) throws Exception {
        JSArray valueAsJSONArray = call.getArray("value");
        if (valueAsJSONArray == null) {
            throw new Exception(BluetoothLowEnergyPlugin.ERROR_VALUE_MISSING);
        }
        return BluetoothLowEnergyHelper.convertJsonArrayToByteArray(valueAsJSONArray);
    }
}
