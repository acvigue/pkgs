package io.capawesome.capacitorjs.plugins.nfc.classes.events;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.nfc.interfaces.Result;

public class NfcLinkDeactivatedEvent implements Result {

    private int reason;

    public NfcLinkDeactivatedEvent(int reason) {
        this.reason = reason;
    }

    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("reason", reason);
        return result;
    }
}
