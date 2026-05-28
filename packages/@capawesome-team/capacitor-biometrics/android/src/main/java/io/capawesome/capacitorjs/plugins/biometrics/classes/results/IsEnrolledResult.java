package io.capawesome.capacitorjs.plugins.biometrics.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.biometrics.interfaces.Result;

public class IsEnrolledResult implements Result {

    private final boolean isEnrolled;

    public IsEnrolledResult(boolean isEnrolled) {
        this.isEnrolled = isEnrolled;
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isEnrolled", isEnrolled);
        return result;
    }
}
