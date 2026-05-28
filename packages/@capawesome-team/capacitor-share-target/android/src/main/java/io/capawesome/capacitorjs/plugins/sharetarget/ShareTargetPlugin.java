package io.capawesome.capacitorjs.plugins.sharetarget;

import android.content.Intent;
import android.util.Log;
import androidx.annotation.NonNull;
import com.getcapacitor.Plugin;
import com.getcapacitor.annotation.CapacitorPlugin;
import io.capawesome.capacitorjs.plugins.sharetarget.classes.CustomExceptions;
import io.capawesome.capacitorjs.plugins.sharetarget.classes.events.ShareReceivedEvent;
import io.capawesome.capacitorjs.plugins.sharetarget.interfaces.EmptyCallback;

@CapacitorPlugin(name = "ShareTarget")
public class ShareTargetPlugin extends Plugin {

    public static final String TAG = "ShareTargetPlugin";
    public static final String SHARE_RECEIVED_EVENT = "shareReceived";

    private ShareTarget implementation;

    @Override
    public void load() {
        super.load();
        implementation = new ShareTarget(this);
    }

    public void notifyShareReceived(@NonNull ShareReceivedEvent event) {
        notifyListeners(SHARE_RECEIVED_EVENT, event.toJSObject(), true);
    }

    @Override
    protected void handleOnNewIntent(Intent intent) {
        super.handleOnNewIntent(intent);
        if (isShareIntent(intent)) {
            handleShareIntent(intent);
        }
    }

    private void handleShareIntent(@NonNull Intent intent) {
        try {
            implementation.handleIntent(intent);
        } catch (Exception exception) {
            Log.e(TAG, "Error handling share intent", exception);
        }
    }

    private boolean isShareIntent(@NonNull Intent intent) {
        String action = intent.getAction();
        return Intent.ACTION_SEND.equals(action) || Intent.ACTION_SEND_MULTIPLE.equals(action);
    }
}
