package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.events;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.Result;

public class BoundaryEvent implements Result {

    private final int endIndex;
    private final int startIndex;

    @NonNull
    private final String utteranceId;

    @NonNull
    private final String word;

    public BoundaryEvent(int endIndex, int startIndex, @NonNull String utteranceId, @NonNull String word) {
        this.endIndex = endIndex;
        this.startIndex = startIndex;
        this.utteranceId = utteranceId;
        this.word = word;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("endIndex", endIndex);
        result.put("startIndex", startIndex);
        result.put("utteranceId", utteranceId);
        result.put("word", word);
        return result;
    }
}
