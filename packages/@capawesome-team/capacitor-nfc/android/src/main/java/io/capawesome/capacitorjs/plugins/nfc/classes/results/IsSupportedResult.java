package io.capawesome.capacitorjs.plugins.nfc.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.nfc.interfaces.Result;

public class IsSupportedResult implements Result {

    private boolean isHceSupported;

    private boolean isNfcSupported;

    public IsSupportedResult(boolean isHceSupported, boolean isNfcSupported) {
        this.isHceSupported = isHceSupported;
        this.isNfcSupported = isNfcSupported;
    }

    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isSupported", isNfcSupported);
        result.put("hce", isHceSupported);
        result.put("nfc", isNfcSupported);
        return result;
    }
}
