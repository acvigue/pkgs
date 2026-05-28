package io.capawesome.capacitorjs.plugins.biometrics.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.biometrics.enums.BiometricStrength;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.Result;

public class GetBiometricStrengthLevelResult implements Result {

    @NonNull
    private final BiometricStrength strengthLevel;

    public GetBiometricStrengthLevelResult(@NonNull BiometricStrength strengthLevel) {
        this.strengthLevel = strengthLevel;
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("strengthLevel", strengthLevel.toString());
        return result;
    }
}
