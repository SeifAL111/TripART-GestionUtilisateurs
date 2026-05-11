package utils;

import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {

    public static String hashPassword(String passwordPlaintext) {
        return BCrypt.hashpw(passwordPlaintext, BCrypt.gensalt(12));
    }

    public static boolean checkPassword(String passwordPlaintext, String storedHash) {
        if (storedHash == null || !storedHash.startsWith("$2a$")) {
            return false;
        }
        return BCrypt.checkpw(passwordPlaintext, storedHash);
    }

    public static void updateStrengthIndicator(String password, ProgressBar bar, Label label) {
        if (password == null || password.isEmpty()) {
            bar.setProgress(0);
            bar.setStyle("-fx-strength-color: #E2E8F0;");
            label.setText("Force : Vide");
            return;
        }

        double strength = 0;
        if (password.length() >= 8) strength += 0.25;
        if (password.matches(".*[A-Z].*")) strength += 0.25;
        if (password.matches(".*[0-9].*")) strength += 0.25;
        if (password.matches(".*[@#$%^&+=!].*")) strength += 0.25;

        bar.setProgress(strength);

        String color;
        String text;
        if (strength <= 0.25) {
            color = "#EF4444"; text = "Force : Très faible";
        } else if (strength <= 0.50) {
            color = "#F59E0B"; text = "Force : Moyen";
        } else if (strength <= 0.75) {
            color = "#3B82F6"; text = "Force : Fort";
        } else {
            color = "#10B981"; text = "Force : Très sécurisé";
        }

        bar.setStyle("-fx-strength-color: " + color + ";");
        label.setText(text);
    }
}