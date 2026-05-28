package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.Result;

public class SynthesizeToFileResult implements Result {

    @NonNull
    private final String path;

    @NonNull
    private final String utteranceId;

    public SynthesizeToFileResult(@NonNull String path, @NonNull String utteranceId) {
        this.path = path;
        this.utteranceId = utteranceId;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("path", path);
        result.put("utteranceId", utteranceId);
        return result;
    }
}
