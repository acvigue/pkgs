package io.capawesome.capacitorjs.plugins.purchases.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.purchases.interfaces.Result;

public class IsIntroOfferAvailableForProductResult implements Result {

    private final boolean isIntroOfferAvailable;

    public IsIntroOfferAvailableForProductResult(boolean isIntroOfferAvailable) {
        this.isIntroOfferAvailable = isIntroOfferAvailable;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isIntroOfferAvailable", isIntroOfferAvailable);
        return result;
    }
}
