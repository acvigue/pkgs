package io.capawesome.capacitorjs.plugins.biometrics.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.biometrics.enums.BiometricType;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.Result;

public class GetBiometricTypeResult implements Result {

    @NonNull
    private final BiometricType biometricType;

    public GetBiometricTypeResult(@NonNull BiometricType biometricType) {
        this.biometricType = biometricType;
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("biometricType", biometricType.toString());
        return result;
    }
}
