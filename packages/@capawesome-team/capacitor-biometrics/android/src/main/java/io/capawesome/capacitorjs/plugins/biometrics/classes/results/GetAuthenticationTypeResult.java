package io.capawesome.capacitorjs.plugins.biometrics.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.biometrics.enums.AuthenticationType;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.Result;

public class GetAuthenticationTypeResult implements Result {

    @NonNull
    private final AuthenticationType authenticationType;

    public GetAuthenticationTypeResult(@NonNull AuthenticationType authenticationType) {
        this.authenticationType = authenticationType;
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("authenticationType", authenticationType.toString());
        return result;
    }
}
