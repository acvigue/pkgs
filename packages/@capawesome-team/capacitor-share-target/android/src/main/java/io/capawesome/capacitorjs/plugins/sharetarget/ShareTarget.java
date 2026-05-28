package io.capawesome.capacitorjs.plugins.sharetarget;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Log;
import android.webkit.MimeTypeMap;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.exifinterface.media.ExifInterface;
import io.capawesome.capacitorjs.plugins.sharetarget.classes.SharedFile;
import io.capawesome.capacitorjs.plugins.sharetarget.classes.events.ShareReceivedEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ShareTarget {

    private static final String TAG = "ShareTarget";

    @NonNull
    private final ShareTargetPlugin plugin;

    public ShareTarget(@NonNull ShareTargetPlugin plugin) {
        this.plugin = plugin;
    }

    public void handleIntent(@NonNull Intent intent) {
        String action = intent.getAction();
        String type = intent.getType();

        if (Intent.ACTION_SEND.equals(action)) {
            handleSendIntent(intent, type);
        } else if (Intent.ACTION_SEND_MULTIPLE.equals(action)) {
            handleSendMultipleIntent(intent, type);
        }
    }

    private void handleSendIntent(@NonNull Intent intent, @Nullable String type) {
        String title = intent.getStringExtra(Intent.EXTRA_TITLE);
        String text = intent.getStringExtra(Intent.EXTRA_TEXT);
        Uri uri = intent.getParcelableExtra(Intent.EXTRA_STREAM);

        List<SharedFile> files = null;
        if (uri != null) {
            files = new ArrayList<>();
            String mimeType = getMimeTypeFromUri(uri);
            String name = getNameFromUri(uri);

            String finalUri = uri.toString();
            if (isImageMimeType(mimeType)) {
                String correctedUri = correctImageOrientation(uri, mimeType);
                if (correctedUri != null) {
                    finalUri = correctedUri;
                }
            }

            SharedFile sharedFile = new SharedFile(mimeType, name, finalUri);
            files.add(sharedFile);
        }

        ShareReceivedEvent event = new ShareReceivedEvent(title, text, files);
        plugin.notifyShareReceived(event);
    }

    private void handleSendMultipleIntent(@NonNull Intent intent, @Nullable String type) {
        String title = intent.getStringExtra(Intent.EXTRA_TITLE);
        String text = intent.getStringExtra(Intent.EXTRA_TEXT);
        ArrayList<Uri> uris = intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);

        List<SharedFile> files = null;
        if (uris != null && !uris.isEmpty()) {
            files = new ArrayList<>();
            for (Uri uri : uris) {
                String mimeType = getMimeTypeFromUri(uri);
                String name = getNameFromUri(uri);

                String finalUri = uri.toString();
                if (isImageMimeType(mimeType)) {
                    String correctedUri = correctImageOrientation(uri, mimeType);
                    if (correctedUri != null) {
                        finalUri = correctedUri;
                    }
                }

                SharedFile sharedFile = new SharedFile(mimeType, name, finalUri);
                files.add(sharedFile);
            }
        }

        ShareReceivedEvent event = new ShareReceivedEvent(title, text, files);
        plugin.notifyShareReceived(event);
    }

    @Nullable
    public String getMimeTypeFromUri(@NonNull Uri uri) {
        return plugin.getBridge().getContext().getContentResolver().getType(uri);
    }

    @Nullable
    public String getNameFromUri(@NonNull Uri uri) {
        String displayName = null;
        String[] projection = { OpenableColumns.DISPLAY_NAME };
        Cursor cursor = plugin.getBridge().getContext().getContentResolver().query(uri, projection, null, null, null);
        if (cursor != null) {
            cursor.moveToFirst();
            int columnIdx = cursor.getColumnIndex(projection[0]);
            displayName = cursor.getString(columnIdx);
            cursor.close();
        }
        if (displayName == null || displayName.length() < 1) {
            displayName = uri.getLastPathSegment();
        }
        return displayName;
    }

    private boolean isImageMimeType(@Nullable String mimeType) {
        return mimeType != null && mimeType.startsWith("image/");
    }

    @Nullable
    private String correctImageOrientation(@NonNull Uri uri, @Nullable String mimeType) {
        try {
            InputStream inputStream = plugin.getBridge().getContext().getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                return null;
            }

            // Read EXIF data
            ExifInterface exifInterface = new ExifInterface(inputStream);
            int orientation = exifInterface.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            inputStream.close();

            // If orientation is normal, no correction needed
            if (orientation == ExifInterface.ORIENTATION_NORMAL || orientation == ExifInterface.ORIENTATION_UNDEFINED) {
                return null;
            }

            // Load the bitmap
            inputStream = plugin.getBridge().getContext().getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                return null;
            }

            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            if (originalBitmap == null) {
                return null;
            }

            // Apply rotation based on EXIF orientation
            Matrix matrix = getRotationMatrix(orientation);
            if (matrix == null) {
                return null;
            }

            Bitmap rotatedBitmap = Bitmap.createBitmap(
                originalBitmap,
                0,
                0,
                originalBitmap.getWidth(),
                originalBitmap.getHeight(),
                matrix,
                true
            );

            if (rotatedBitmap == null) {
                return null;
            }

            // Save corrected image to internal storage
            return saveCorrectedImage(rotatedBitmap, mimeType);
        } catch (IOException e) {
            Log.w(TAG, "Failed to correct image orientation", e);
            return null;
        }
    }

    @Nullable
    private Matrix getRotationMatrix(int orientation) {
        Matrix matrix = new Matrix();

        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.postRotate(90);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.postRotate(180);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.postRotate(270);
                break;
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.preScale(-1.0f, 1.0f);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.preScale(1.0f, -1.0f);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                matrix.postRotate(90);
                matrix.preScale(-1.0f, 1.0f);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                matrix.postRotate(-90);
                matrix.preScale(-1.0f, 1.0f);
                break;
            default:
                return null;
        }

        return matrix;
    }

    @Nullable
    private String saveCorrectedImage(@NonNull Bitmap bitmap, @Nullable String mimeType) {
        try {
            File cacheDir = plugin.getBridge().getContext().getCacheDir();
            String fileName = UUID.randomUUID().toString();
            String extension = getFileExtensionFromMimeType(mimeType);

            File imageFile = new File(cacheDir, fileName + extension);
            FileOutputStream outputStream = new FileOutputStream(imageFile);

            Bitmap.CompressFormat format = Bitmap.CompressFormat.JPEG;
            if ("image/png".equals(mimeType)) {
                format = Bitmap.CompressFormat.PNG;
            }

            bitmap.compress(format, 90, outputStream);
            outputStream.close();

            return Uri.fromFile(imageFile).toString();
        } catch (IOException e) {
            Log.w(TAG, "Failed to save corrected image", e);
            return null;
        }
    }

    @NonNull
    private String getFileExtensionFromMimeType(@Nullable String mimeType) {
        if ("image/png".equals(mimeType)) {
            return ".png";
        } else if ("image/webp".equals(mimeType)) {
            return ".webp";
        } else {
            return ".jpg";
        }
    }
}
