package io.capawesome.capacitorjs.plugins.bluetoothle.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.bluetoothle.BluetoothLowEnergyPlugin;

public class ConnectOptions {

    private boolean autoConnect = false;

    private boolean autoReconnect = false;

    @NonNull
    private String deviceId;

    public ConnectOptions(PluginCall call) throws Exception {
        this.autoConnect = Boolean.TRUE.equals(call.getBoolean("autoConnect", false));
        this.autoReconnect = Boolean.TRUE.equals(call.getBoolean("autoReconnect", false));
        this.deviceId = getDeviceIdFromCall(call);
    }

    public boolean getAutoConnect() {
        return autoConnect;
    }

    public boolean getAutoReconnect() {
        return autoReconnect;
    }

    @NonNull
    public String getDeviceId() {
        return deviceId;
    }

    @NonNull
    private String getDeviceIdFromCall(PluginCall call) throws Exception {
        String deviceId = call.getString("deviceId");
        if (deviceId == null) {
            throw new Exception(BluetoothLowEnergyPlugin.ERROR_DEVICE_ID_MISSING);
        }
        return deviceId;
    }
}
