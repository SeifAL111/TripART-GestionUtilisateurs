package tools;

import javafx.fxml.FXMLLoader;
import javafx.geometry.NodeOrientation;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;

public final class I18n {

    private static final String BUNDLE_BASE = "i18n.messages";

    public static final Locale FR = Locale.FRENCH;
    public static final Locale EN = Locale.ENGLISH;
    public static final Locale AR = Locale.forLanguageTag("ar");

    private static Locale currentLocale = FR;

    private I18n() {
    }

    public static Locale getCurrentLocale() {
        return currentLocale;
    }

    public static void setLocale(Locale locale) {
        currentLocale = locale;
    }

    public static ResourceBundle getBundle() {
        return ResourceBundle.getBundle(BUNDLE_BASE, currentLocale);
    }

    public static void loadScene(Stage stage, String fxmlPath, String cssPath) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(I18n.class.getResource(fxmlPath)),
                    getBundle()
            );

            Parent root = loader.load();

            if ("ar".equals(currentLocale.getLanguage())) {
                root.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
            } else {
                root.setNodeOrientation(NodeOrientation.LEFT_TO_RIGHT);
            }

            Scene scene = new Scene(root);

            if (cssPath != null && !cssPath.isBlank()) {
                scene.getStylesheets().add(
                        Objects.requireNonNull(I18n.class.getResource(cssPath)).toExternalForm()
                );
            }

            stage.setTitle(getBundle().getString("app.title"));
            stage.setScene(scene);

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors du chargement de la langue", e);
        }
    }
}