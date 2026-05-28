package io.capawesome.capacitorjs.plugins.speechrecognition.interfaces;

import androidx.annotation.NonNull;

public interface NonEmptyEventCallback<T extends Result> extends Callback {
    void success(@NonNull T result);
    void release();
}
