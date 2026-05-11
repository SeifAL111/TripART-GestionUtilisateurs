package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import services.ServiceUtilisateur;
import java.io.IOException;

public class VerifCodeController {

    @FXML
    private TextField codeField;

    private final ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur();

    private String userEmail;

    public void setUserEmail(String email) {
        this.userEmail = email;
    }

    @FXML
    private void handleVerify(ActionEvent event) {
        String codeSaisi = codeField.getText().trim();

        if (codeSaisi.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Champ vide", "Veuillez entrer le code à 6 chiffres.");
            return;
        }

        if (serviceUtilisateur.verifierCode(userEmail, codeSaisi)) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Code valide ! Vous pouvez maintenant changer votre mot de passe.");
            redirectionVersNouveauMdp(event);
        } else {
            showAlert(Alert.AlertType.ERROR, "Code invalide", "Le code saisi est incorrect. Veuillez réessayer.");
        }
    }


    private void redirectionVersNouveauMdp(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/NouveauMdp.fxml"));
            Parent root = loader.load();

            NouveauMdpController controller = loader.getController();

            controller.setUserEmail(this.userEmail);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/MdpOublie.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/utilisateurs.css").toExternalForm());
        alert.showAndWait();
    }
}