package io.capawesome.capacitorjs.plugins.nfc.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.nfc.interfaces.Result;

public class IsAvailableResult implements Result {

    private final boolean isHceSupported;

    private final boolean isNfcSupported;

    public IsAvailableResult(boolean isHceSupported, boolean isNfcSupported) {
        this.isHceSupported = isHceSupported;
        this.isNfcSupported = isNfcSupported;
    }

    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("hce", isHceSupported);
        result.put("nfc", isNfcSupported);
        return result;
    }
}
