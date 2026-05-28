package io.capawesome.capacitorjs.plugins.printer;

import android.net.Uri;
import androidx.annotation.NonNull;
import com.getcapacitor.Logger;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import io.capawesome.capacitorjs.plugins.printer.classes.options.PrintBase64Options;
import io.capawesome.capacitorjs.plugins.printer.classes.options.PrintFileOptions;
import io.capawesome.capacitorjs.plugins.printer.classes.options.PrintHtmlOptions;
import io.capawesome.capacitorjs.plugins.printer.classes.options.PrintPdfOptions;
import io.capawesome.capacitorjs.plugins.printer.classes.options.PrintWebViewOptions;
import io.capawesome.capacitorjs.plugins.printer.interfaces.EmptyResultCallback;

@CapacitorPlugin(name = "Printer")
public class PrinterPlugin extends Plugin {

    public static final String TAG = "PrinterPlugin";
    public static final String ERROR_UNKNOWN_ERROR = "An unknown error has occurred.";
    public static final String ERROR_HTML_MISSING = "html must be provided.";
    public static final String ERROR_PATH_MISSING = "path must be provided.";
    public static final String ERROR_DATA_MISSING = "data must be provided.";
    public static final String ERROR_FILE_NOT_EXIST = "File does not exist.";
    public static final String ERROR_MIMETYPE_INVALID = "mimeType is invalid.";
    public static final String ERROR_MIMETYPE_MISSING = "mimeType must be provided.";
    public static final String ERROR_DATA_INVALID = "data is invalid.";
    private Printer implementation;

    @Override
    public void load() {
        implementation = new Printer(this);
    }

    @PluginMethod
    public void printBase64(PluginCall call) {
        try {
            PrintBase64Options options = new PrintBase64Options(call);
            EmptyResultCallback callback = new EmptyResultCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    Logger.error(TAG, exception.getMessage(), exception);
                    rejectCall(call, exception);
                }
            };

            implementation.printBase64(options, callback);
        } catch (Exception exception) {
            Logger.error(TAG, exception.getMessage(), exception);
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void printFile(PluginCall call) {
        try {
            PrintFileOptions options = new PrintFileOptions(call);
            EmptyResultCallback callback = new EmptyResultCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    Logger.error(TAG, exception.getMessage(), exception);
                    rejectCall(call, exception);
                }
            };

            Uri uri = implementation.getUriByPath(options.getPath());
            boolean fileExists = implementation.isFileExists(uri);
            if (!fileExists) {
                call.reject(ERROR_FILE_NOT_EXIST);
                return;
            }

            implementation.printFile(options, callback);
        } catch (Exception exception) {
            Logger.error(TAG, exception.getMessage(), exception);
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void printHtml(PluginCall call) {
        try {
            String name = call.getString("name", "Document");
            String html = call.getString("html");
            if (html == null) {
                call.reject(ERROR_HTML_MISSING);
                return;
            }

            PrintHtmlOptions options = new PrintHtmlOptions(name, html);
            EmptyResultCallback callback = new EmptyResultCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    Logger.error(TAG, exception.getMessage(), exception);
                    rejectCall(call, exception);
                }
            };

            implementation.printHtml(options, callback);
        } catch (Exception exception) {
            Logger.error(TAG, exception.getMessage(), exception);
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void printPdf(PluginCall call) {
        try {
            String name = call.getString("name", "Document");
            String path = call.getString("path");
            if (path == null) {
                call.reject(ERROR_PATH_MISSING);
                return;
            }

            Uri uri = implementation.getUriByPath(path);
            boolean fileExists = implementation.isFileExists(uri);
            if (!fileExists) {
                call.reject(ERROR_FILE_NOT_EXIST);
                return;
            }

            PrintPdfOptions options = new PrintPdfOptions(name, uri);
            EmptyResultCallback callback = new EmptyResultCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    Logger.error(TAG, exception.getMessage(), exception);
                    rejectCall(call, exception);
                }
            };

            implementation.printPdf(options, callback);
        } catch (Exception exception) {
            Logger.error(TAG, exception.getMessage(), exception);
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void printWebView(PluginCall call) {
        try {
            String name = call.getString("name", "Document");

            PrintWebViewOptions options = new PrintWebViewOptions(name);
            EmptyResultCallback callback = new EmptyResultCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    Logger.error(TAG, exception.getMessage(), exception);
                    rejectCall(call, exception);
                }
            };

            implementation.printWebView(options, callback);
        } catch (Exception exception) {
            Logger.error(TAG, exception.getMessage(), exception);
            rejectCall(call, exception);
        }
    }

    private void rejectCall(@NonNull PluginCall call, @NonNull Exception exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = ERROR_UNKNOWN_ERROR;
        }
        Logger.error(TAG, message, exception);
        call.reject(message);
    }

    private void resolveCall(@NonNull PluginCall call) {
        call.resolve();
    }
}
