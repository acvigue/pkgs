package io.capawesome.capacitorjs.plugins.pedometer.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import io.capawesome.capacitorjs.plugins.pedometer.classes.interfaces.Result;

public class CheckPermissionsResult implements Result {

    @NonNull
    private final String activityRecognitionStatus;

    public CheckPermissionsResult(@NonNull PermissionState activityRecognitionStatus) {
        this.activityRecognitionStatus = activityRecognitionStatus.toString();
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("activityRecognition", activityRecognitionStatus);
        return result;
    }
}
