package io.capawesome.capacitorjs.plugins.sharetarget.classes;

public class CustomExceptions {

    public static final CustomException UNKNOWN_ERROR = new CustomException(null, "An unknown error occurred.");
    public static final CustomException NO_SHARE_DATA = new CustomException(null, "No share data found in intent.");
}
