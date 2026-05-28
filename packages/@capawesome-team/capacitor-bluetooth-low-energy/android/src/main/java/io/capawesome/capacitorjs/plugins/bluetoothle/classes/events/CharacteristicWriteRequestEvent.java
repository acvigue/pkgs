package io.capawesome.capacitorjs.plugins.bluetoothle.classes.events;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.bluetoothle.BluetoothLowEnergyHelper;
import io.capawesome.capacitorjs.plugins.bluetoothle.interfaces.Result;
import java.util.UUID;

public class CharacteristicWriteRequestEvent implements Result {

    @NonNull
    private UUID characteristicId;

    @NonNull
    private UUID serviceId;

    @NonNull
    private byte[] value;

    public CharacteristicWriteRequestEvent(@NonNull UUID characteristicId, @NonNull UUID serviceId, @NonNull byte[] value) {
        this.characteristicId = characteristicId;
        this.serviceId = serviceId;
        this.value = value;
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("characteristicId", characteristicId.toString());
        result.put("serviceId", serviceId.toString());
        result.put("value", BluetoothLowEnergyHelper.convertBytesToJsonArray(value));
        return result;
    }
}
