package io.capawesome.capacitorjs.plugins.biometrics.classes;

public class CustomExceptions {

    public static final CustomException ENROLLMENT_EXISTS = new CustomException(null, "At least one biometric method is already enrolled.");
    public static final CustomException NOT_ENROLLED = new CustomException("NOT_ENROLLED", "No biometric enrolled.");
    public static final CustomException LOCKOUT = new CustomException("LOCKOUT", "Authentication is locked out.");
    public static final CustomException NOT_ACTIVE = new CustomException(null, "No active authentication session to cancel.");
    public static final CustomException NOT_AUTHENTICATED = new CustomException(null, "User is not authenticated.");
    public static final CustomException SYSTEM_CANCELED = new CustomException("SYSTEM_CANCELED", "System canceled the authentication.");
    public static final CustomException TIMEOUT = new CustomException("TIMEOUT", "Authentication timed out.");
    public static final CustomException USER_CANCELED = new CustomException("USER_CANCELED", "User canceled the operation.");
    public static final CustomException UNAVAILABLE = new CustomException("UNAVAILABLE", "Not available on this device.");
}
