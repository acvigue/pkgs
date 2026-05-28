package io.capawesome.capacitorjs.plugins.printer.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.printer.PrinterPlugin;

public class PrintFileOptions extends PrintOptions {

    @NonNull
    private final String path;

    @NonNull
    private final String mimeType;

    public PrintFileOptions(@NonNull PluginCall call) throws Exception {
        super(call);
        this.path = this.getPathFromCall(call);
        this.mimeType = this.getMimeTypeFromCall(call);
    }

    @NonNull
    public String getPath() {
        return this.path;
    }

    @NonNull
    public String getMimeType() {
        return this.mimeType;
    }

    @NonNull
    private String getPathFromCall(PluginCall call) throws Exception {
        String path = call.getString("path");
        if (path == null) {
            throw new Exception(PrinterPlugin.ERROR_PATH_MISSING);
        }
        return path;
    }

    @NonNull
    private String getMimeTypeFromCall(PluginCall call) throws Exception {
        String mimeType = call.getString("mimeType");
        if (mimeType == null) {
            throw new Exception(PrinterPlugin.ERROR_MIMETYPE_MISSING);
        }
        return mimeType;
    }
}
