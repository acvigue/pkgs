package io.capawesome.capacitorjs.plugins.audioplayer.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.audioplayer.interfaces.Result;

public class IsPlayingResult implements Result {

    private final boolean isPlaying;

    public IsPlayingResult(boolean isPlaying) {
        this.isPlaying = isPlaying;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isPlaying", isPlaying);
        return result;
    }
}
