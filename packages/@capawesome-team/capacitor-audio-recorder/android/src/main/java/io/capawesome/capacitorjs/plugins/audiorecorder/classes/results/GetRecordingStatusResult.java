package io.capawesome.capacitorjs.plugins.audiorecorder.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.audiorecorder.enums.RecordingStatus;
import io.capawesome.capacitorjs.plugins.audiorecorder.interfaces.Result;

public class GetRecordingStatusResult implements Result {

    @NonNull
    private final RecordingStatus status;

    public GetRecordingStatusResult(@NonNull final RecordingStatus status) {
        this.status = status;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("status", status.toString());
        return result;
    }
}
