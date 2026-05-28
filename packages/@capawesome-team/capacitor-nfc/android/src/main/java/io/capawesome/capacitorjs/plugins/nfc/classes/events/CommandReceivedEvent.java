package io.capawesome.capacitorjs.plugins.nfc.classes.events;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.nfc.NfcHelper;
import io.capawesome.capacitorjs.plugins.nfc.interfaces.Result;
import org.json.JSONArray;

public class CommandReceivedEvent implements Result {

    @NonNull
    private byte[] data;

    public CommandReceivedEvent(@NonNull byte[] data) {
        this.data = data;
    }

    public JSObject toJSObject() {
        JSONArray dataAsJsonArray = NfcHelper.convertByteArrayToJsonArray(data);

        JSObject result = new JSObject();
        result.put("data", dataAsJsonArray);
        return result;
    }
}
