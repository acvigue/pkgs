package io.capawesome.capacitorjs.plugins.bluetoothle.classes.results;

import android.bluetooth.BluetoothGattService;
import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.bluetoothle.classes.Service;
import io.capawesome.capacitorjs.plugins.bluetoothle.interfaces.Result;
import java.util.ArrayList;
import java.util.List;

public class GetServicesResult implements Result {

    private List<Service> services;

    public GetServicesResult(List<BluetoothGattService> services) {
        this.services = new ArrayList<>();
        for (BluetoothGattService service : services) {
            this.services.add(new Service(service));
        }
    }

    @NonNull
    public JSObject toJSObject() {
        JSArray servicesResult = new JSArray();
        for (Service service : services) {
            servicesResult.put(service.toJSObject());
        }

        JSObject result = new JSObject();
        result.put("services", servicesResult);
        return result;
    }
}
