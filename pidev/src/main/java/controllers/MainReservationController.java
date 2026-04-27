package controllers;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainReservationController extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/FrontOffice.fxml"));
        Scene scene = new Scene(loader.load(), 1450, 900);

        stage.setTitle("FrontOffice Hébergement");
        stage.setMinWidth(1200);
        stage.setMinHeight(800);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}