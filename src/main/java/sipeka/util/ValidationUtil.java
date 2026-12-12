package sipeka.util;

public final class ValidationUtil {
    private ValidationUtil() { }
    public static boolean isNikValid(String nik) { return nik != null && nik.matches("[0-9]{16}"); }
    public static boolean isUsernameValid(String username) { return username != null && username.matches("[A-Za-z0-9._-]{4,32}"); }
    public static boolean isPasswordValid(String password) { return password != null && password.length() >= 8; }
    public static boolean isRange(int value, int min, int max) { return value >= min && value <= max; }
    public static String maskNik(String nik) {
        return nik == null || nik.length() != 16 ? "-" : nik.substring(0, 4) + "********" + nik.substring(12);
    }
}
