package io.capawesome.capacitorjs.plugins.printer;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class PrinterHelper {

    public static void copyInputStreamToOutputStream(@NonNull InputStream input, @NonNull OutputStream output) throws IOException {
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = input.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
        closeStream(output);
    }

    public static void closeStream(@Nullable Closeable stream) {
        try {
            if (stream != null) {
                stream.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @NonNull
    public static InputStream openBase64(@NonNull String base64) {
        base64 = base64.replaceFirst("data:[a-zA-Z+/]+;base64,", "");
        byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
        return new ByteArrayInputStream(bytes);
    }

    @Nullable
    public static Bitmap decodeBase64(@NonNull String base64) {
        base64 = base64.replaceFirst("data:[a-zA-Z+/]+;base64,", "");
        byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }
}
