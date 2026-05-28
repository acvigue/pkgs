package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.speechsynthesis.SpeechSynthesisPlugin;
import io.capawesome.capacitorjs.plugins.speechsynthesis.enums.QueueStrategy;
import java.util.Locale;
import java.util.Objects;

public class SynthesizeToFileOptions extends SpeakOptions {

    public SynthesizeToFileOptions(@NonNull PluginCall call) throws Exception {
        super(call);
    }
}
