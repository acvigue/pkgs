package io.capawesome.capacitorjs.plugins.bluetoothle.classes;

import android.bluetooth.BluetoothGattService;
import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.bluetoothle.BluetoothLowEnergyPlugin;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class Service {

    @NonNull
    private List<Characteristic> characteristics;

    @NonNull
    private UUID id;

    public Service(@NonNull BluetoothGattService service) {
        this.id = service.getUuid();
        this.characteristics = new ArrayList<>();
        for (android.bluetooth.BluetoothGattCharacteristic characteristic : service.getCharacteristics()) {
            this.characteristics.add(new Characteristic(characteristic));
        }
    }

    public Service(@NonNull JSObject data) throws Exception {
        this.id = UUID.fromString(data.getString("id"));
        this.characteristics = getCharacteristicsFromJSObject(data);
    }

    @NonNull
    public static Service fromJSONObject(JSONObject data) throws Exception {
        return new Service(JSObject.fromJSONObject(data));
    }

    @NonNull
    public List<Characteristic> getCharacteristics() {
        return characteristics;
    }

    @NonNull
    public UUID getId() {
        return id;
    }

    @NonNull
    public JSObject toJSObject() {
        JSArray characteristicsResult = new JSArray();
        for (Characteristic characteristic : characteristics) {
            characteristicsResult.put(characteristic.toJSObject());
        }

        JSObject result = new JSObject();
        result.put("id", id.toString());
        result.put("characteristics", characteristicsResult);
        return result;
    }

    @NonNull
    private List<Characteristic> getCharacteristicsFromJSObject(@NonNull JSObject data) throws Exception {
        List<JSObject> valueAsList = new ArrayList<>();
        try {
            JSONArray valueAsJSONArray = data.getJSONArray("characteristics");
            for (int i = 0; i < valueAsJSONArray.length(); i++) {
                JSONObject value = valueAsJSONArray.getJSONObject(i);
                valueAsList.add(JSObject.fromJSONObject(value));
            }
        } catch (JSONException e) {
            throw new Exception(BluetoothLowEnergyPlugin.ERROR_CHARACTERISTICS_INVALID);
        }
        ArrayList<Characteristic> characteristics = new ArrayList<>();
        for (JSONObject value : valueAsList) {
            Characteristic characteristic = Characteristic.fromJSONObject(value);
            characteristics.add(characteristic);
        }
        return characteristics;
    }
}
