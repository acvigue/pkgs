package io.capawesome.capacitorjs.plugins.biometrics.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.Result;

public class HasDeviceCredentialResult implements Result {

    private final boolean hasDeviceCredential;

    public HasDeviceCredentialResult(boolean hasDeviceCredential) {
        this.hasDeviceCredential = hasDeviceCredential;
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("hasDeviceCredential", hasDeviceCredential);
        return result;
    }
}
