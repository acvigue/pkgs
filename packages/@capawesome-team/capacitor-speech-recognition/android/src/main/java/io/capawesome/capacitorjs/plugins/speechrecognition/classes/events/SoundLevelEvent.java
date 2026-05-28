package io.capawesome.capacitorjs.plugins.speechrecognition.classes.events;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.Result;

public class SoundLevelEvent implements Result {

    private final int level;

    public SoundLevelEvent(int level) {
        this.level = level;
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("level", level);
        return result;
    }
}
