package utils;

public class ValidationUtils {
    private static final String PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";

    public static boolean estMotDePasseFort(String password) {
        if (password == null) return false;
        return password.matches(PASSWORD_REGEX);
    }
}