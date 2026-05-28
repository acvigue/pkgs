package io.capawesome.capacitorjs.plugins.nfc;

import android.nfc.cardemulation.HostApduService;
import android.os.Bundle;
import androidx.annotation.Nullable;

public class NfcHostApduService extends HostApduService {

    interface NfcHostApduServiceListener {
        byte[] processCommandApdu(byte[] apdu, Bundle extras);
        void onDeactivated(int reason);
    }

    @Nullable
    private static NfcHostApduService instance;

    @Nullable
    private static NfcHostApduServiceListener listener;

    public static boolean sendResponse(byte[] responseApdu) {
        if (instance == null) {
            return false;
        } else {
            instance.sendResponseApdu(responseApdu);
            return true;
        }
    }

    public static void setListener(NfcHostApduServiceListener listener) {
        NfcHostApduService service = new NfcHostApduService();
        service.listener = listener;
    }

    @Override
    public byte[] processCommandApdu(byte[] apdu, Bundle extras) {
        // Save the instance in a static variable to be able to send responses
        instance = this;
        if (listener == null) {
            return null;
        }
        return listener.processCommandApdu(apdu, extras);
    }

    @Override
    public void onDeactivated(int reason) {
        if (listener != null) {
            listener.onDeactivated(reason);
        }
    }
}
