package io.capawesome.capacitorjs.plugins.bluetoothle.classes;

import android.bluetooth.BluetoothGattDescriptor;
import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import java.util.UUID;
import org.json.JSONObject;

public class Descriptor {

    @NonNull
    private UUID id;

    public Descriptor(BluetoothGattDescriptor descriptor) {
        this.id = descriptor.getUuid();
    }

    public Descriptor(@NonNull JSObject data) {
        this.id = UUID.fromString(data.getString("id"));
    }

    public static Descriptor fromJSONObject(JSONObject data) throws Exception {
        return new Descriptor(JSObject.fromJSONObject(data));
    }

    @NonNull
    public BluetoothGattDescriptor toBluetoothGattDescriptor() {
        return new BluetoothGattDescriptor(id, 0);
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("id", id.toString());
        return result;
    }
}
