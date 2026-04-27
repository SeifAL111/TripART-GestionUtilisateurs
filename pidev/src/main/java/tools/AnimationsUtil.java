package tools;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.util.Duration;

public class AnimationsUtil {

    public static void slideStageFromTop(Stage stage) {
        if (stage == null || stage.getScene() == null || stage.getScene().getRoot() == null) {
            return;
        }

        Parent root = stage.getScene().getRoot();

        double finalY = stage.getY();
        double startY = -stage.getHeight();

        DoubleProperty yProxy = new SimpleDoubleProperty(startY);
        yProxy.addListener((obs, oldValue, newValue) -> stage.setY(newValue.doubleValue()));

        stage.setY(startY);
        root.setOpacity(0);

        Timeline slide = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(yProxy, startY, Interpolator.EASE_BOTH)
                ),
                new KeyFrame(
                        Duration.millis(800),
                        new KeyValue(yProxy, finalY, Interpolator.EASE_BOTH)
                )
        );

        FadeTransition fade = new FadeTransition(Duration.millis(800), root);
        fade.setFromValue(0);
        fade.setToValue(1);

        ParallelTransition animation = new ParallelTransition(slide, fade);
        animation.play();
    }
}