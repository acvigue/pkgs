package io.capawesome.capacitorjs.plugins.printer.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import java.util.Objects;

public class PrintOptions {

    @NonNull
    private final String name;

    public PrintOptions(@NonNull PluginCall call) {
        this.name = Objects.requireNonNullElse(call.getString("name"), "Document");
    }

    public PrintOptions(@NonNull String name) {
        this.name = name;
    }

    @NonNull
    public String getName() {
        return name;
    }
}
