package main;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;
import tools.I18n;

public class MainFX extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        I18n.setLocale(I18n.FR);
        I18n.loadScene(stage, "/FrontOffice.fxml", "/frontoffice.css");

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();

        stage.setWidth(Math.min(1400, bounds.getWidth() * 0.92));
        stage.setHeight(Math.min(850, bounds.getHeight() * 0.92));

        stage.setMinWidth(1100);
        stage.setMinHeight(700);

        stage.centerOnScreen();
        stage.show();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void reloadCurrentScene() {
        I18n.loadScene(primaryStage, "/FrontOffice.fxml", "/frontoffice.css");

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        primaryStage.setWidth(Math.min(1400, bounds.getWidth() * 0.92));
        primaryStage.setHeight(Math.min(850, bounds.getHeight() * 0.92));
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}