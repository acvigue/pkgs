package io.capawesome.capacitorjs.plugins.audioplayer.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.audioplayer.AudioPlayerPlugin;

public class SetRateOptions {

    private final float rate;

    public SetRateOptions(@NonNull PluginCall call) throws Exception {
        this.rate = getRateFromCall(call);
    }

    public float getRate() {
        return rate;
    }

    private static float getRateFromCall(@NonNull PluginCall call) throws Exception {
        Float rate = call.getFloat("rate");
        if (rate == null) {
            throw new Exception(AudioPlayerPlugin.ERROR_RATE_MISSING);
        }
        return rate;
    }
}
