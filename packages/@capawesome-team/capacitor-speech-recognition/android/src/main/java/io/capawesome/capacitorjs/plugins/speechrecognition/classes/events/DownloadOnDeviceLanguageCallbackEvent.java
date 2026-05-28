package io.capawesome.capacitorjs.plugins.speechrecognition.classes.events;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.Result;

public class DownloadOnDeviceLanguageCallbackEvent implements Result {

    private final double progress;
    private final boolean completed;

    public DownloadOnDeviceLanguageCallbackEvent(double progress, boolean completed) {
        this.progress = progress;
        this.completed = completed;
    }

    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("progress", progress);
        result.put("completed", completed);
        return result;
    }
}
