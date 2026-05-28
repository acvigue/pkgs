package io.capawesome.capacitorjs.plugins.printer.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.printer.PrinterPlugin;

public class PrintBase64Options extends PrintOptions {

    @NonNull
    private final String data;

    @NonNull
    private final String mimeType;

    public PrintBase64Options(@NonNull PluginCall call) throws Exception {
        super(call);
        this.data = this.getDataFromCall(call);
        this.mimeType = this.getMimeTypeFromCall(call);
    }

    @NonNull
    public String getData() {
        return this.data;
    }

    @NonNull
    public String getMimeType() {
        return this.mimeType;
    }

    @NonNull
    private String getDataFromCall(PluginCall call) throws Exception {
        String data = call.getString("data");
        if (data == null) {
            throw new Exception(PrinterPlugin.ERROR_DATA_MISSING);
        }
        return data;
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
