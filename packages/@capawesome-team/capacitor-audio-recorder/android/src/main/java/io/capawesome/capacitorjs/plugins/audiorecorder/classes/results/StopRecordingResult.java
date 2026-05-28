package io.capawesome.capacitorjs.plugins.audiorecorder.classes.results;

import android.net.Uri;
import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.audiorecorder.interfaces.Result;
import java.io.File;

public class StopRecordingResult implements Result {

    @NonNull
    private final long duration;

    @NonNull
    private final String uri;

    public StopRecordingResult(@NonNull final File outputFile, @NonNull final long duration) {
        this.duration = duration;
        this.uri = Uri.fromFile(outputFile).toString();
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("duration", duration);
        result.put("uri", uri);
        return result;
    }
}
