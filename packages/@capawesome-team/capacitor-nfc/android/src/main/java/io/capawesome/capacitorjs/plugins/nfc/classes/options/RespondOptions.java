package io.capawesome.capacitorjs.plugins.nfc.classes.options;

import androidx.annotation.NonNull;
import io.capawesome.capacitorjs.plugins.nfc.NfcHelper;
import org.json.JSONArray;
import org.json.JSONException;

public class RespondOptions {

    @NonNull
    private byte[] data;

    public RespondOptions(@NonNull JSONArray data) throws JSONException {
        this.data = NfcHelper.convertJsonArrayToByteArray(data);
    }

    @NonNull
    public byte[] getData() {
        return data;
    }
}
