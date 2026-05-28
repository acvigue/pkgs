package io.capawesome.capacitorjs.plugins.mediasession.classes.options;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.mediasession.MediaSessionPlugin;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import org.json.JSONObject;

public class SetMetadataOptions {

    @NonNull
    private final String album;

    @NonNull
    private final String artist;

    @Nullable
    private final Bitmap artwork;

    @NonNull
    private final String title;

    public SetMetadataOptions(@NonNull PluginCall call) throws Exception {
        this.album = getAlbumFromCall(call);
        this.artist = getArtistFromCall(call);
        this.artwork = getArtworkFromCall(call);
        this.title = getTitleFromCall(call);
    }

    @NonNull
    public String getAlbum() {
        return album;
    }

    @NonNull
    public String getArtist() {
        return artist;
    }

    @Nullable
    public Bitmap getArtwork() {
        return artwork;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    private static String getAlbumFromCall(@NonNull PluginCall call) throws Exception {
        String album = call.getString("album");
        if (album == null) {
            throw new Exception(MediaSessionPlugin.ERROR_ALBUM_MISSING);
        }
        return album;
    }

    private static String getArtistFromCall(@NonNull PluginCall call) throws Exception {
        String artist = call.getString("artist");
        if (artist == null) {
            throw new Exception(MediaSessionPlugin.ERROR_ARTIST_MISSING);
        }
        return artist;
    }

    @Nullable
    private static Bitmap getArtworkFromCall(@NonNull PluginCall call) {
        try {
            final List<JSONObject> artworkArray = call.getArray("artwork").toList();
            for (JSONObject artwork : artworkArray) {
                String src = artwork.getString("src");
                return urlToBitmap(src);
            }
            return null;
        } catch (Exception exception) {
            return null;
        }
    }

    private static String getTitleFromCall(@NonNull PluginCall call) throws Exception {
        String title = call.getString("title");
        if (title == null) {
            throw new Exception(MediaSessionPlugin.ERROR_TITLE_MISSING);
        }
        return title;
    }

    @Nullable
    private static Bitmap urlToBitmap(String url) throws Exception {
        final boolean httpUrl = url.startsWith("http");
        if (httpUrl) {
            HttpURLConnection connection = (HttpURLConnection) (new URL(url)).openConnection();
            connection.setDoInput(true);
            connection.connect();
            InputStream inputStream = connection.getInputStream();
            return BitmapFactory.decodeStream(inputStream);
        }

        int base64Index = url.indexOf(";base64,");
        if (base64Index != -1) {
            String base64Data = url.substring(base64Index + 8);
            byte[] decoded = Base64.decode(base64Data, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
        }

        return null;
    }
}
