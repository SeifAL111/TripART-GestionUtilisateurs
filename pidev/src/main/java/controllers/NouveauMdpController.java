package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import services.ServiceUtilisateur;
import entities.Utilisateur;
import java.io.IOException;

public class NouveauMdpController {

    @FXML
    private PasswordField mdpField;

    @FXML
    private TextField mdpTextField;

    @FXML
    private PasswordField confirmMdpField;

    @FXML
    private Button toggleMdpVisible; // Le bouton avec l'icône œil

    private String userEmail;
    private final ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur();


    @FXML
    public void initialize() {
        if (mdpTextField != null && mdpField != null) {
            mdpTextField.textProperty().bindBidirectional(mdpField.textProperty());
        }
    }

    public void setUserEmail(String email) {
        this.userEmail = email;
    }


    @FXML
    private void togglePasswordVisibility(ActionEvent event) {
        if (mdpField.isVisible()) {
            // Passer en mode visible
            mdpField.setVisible(false);
            mdpField.setManaged(false);

            mdpTextField.setVisible(true);
            mdpTextField.setManaged(true);

            toggleMdpVisible.setText("🔒");

            mdpTextField.requestFocus();
            mdpTextField.end();
        } else {
            // Revenir en mode masqué
            mdpField.setVisible(true);
            mdpField.setManaged(true);

            mdpTextField.setVisible(false);
            mdpTextField.setManaged(false);

            toggleMdpVisible.setText("👁");

            mdpField.requestFocus();
            mdpField.end();
        }
    }

    @FXML
    private void handleResetPassword(ActionEvent event) {
        String nvxMdp = mdpField.getText();
        String confirmation = confirmMdpField.getText();

        // --- 1. VÉRIFICATION DES CHAMPS VIDES ---
        if (nvxMdp.isEmpty() || confirmation.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Champ vide", "Veuillez remplir tous les champs de mot de passe.");
            return;
        }

        // --- 2. NOUVEAU : VÉRIFICATION DE LA FORCE DU MOT DE PASSE (REGEX) ---
        // 8 caractères min, 1 Majuscule, 1 Minuscule, 1 Chiffre, 1 Caractère spécial
        String mdpRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";

        if (!nvxMdp.matches(mdpRegex)) {
            showAlert(Alert.AlertType.ERROR, "Sécurité du mot de passe",
                    "Le nouveau mot de passe est trop faible. Il doit contenir au moins :\n" +
                            "- 8 caractères\n" +
                            "- Une majuscule et une minuscule\n" +
                            "- Un chiffre\n" +
                            "- Un caractère spécial (@#$%^&+=!)");
            return;
        }

        // --- 3. VÉRIFICATION DE LA CORRESPONDANCE ---
        if (!nvxMdp.equals(confirmation)) {
            showAlert(Alert.AlertType.ERROR, "Erreur de correspondance", "Les mots de passe ne sont pas identiques.");
            return;
        }

        // --- 4. MISE À JOUR EN BASE DE DONNÉES ---
        Utilisateur user = serviceUtilisateur.chercherParEmail(userEmail);

        if (user != null) {
            String mdpHache = utils.PasswordUtils.hashPassword(nvxMdp);

            user.setMdp(mdpHache);

            serviceUtilisateur.modifier(user);

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Votre mot de passe a été réinitialisé avec succès !");
            redirectToLogin(event);
        }
    }

    private void redirectToLogin(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Login.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            System.err.println("Erreur redirection : " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        try {
            alert.getDialogPane().getStylesheets().add(getClass().getResource("/utilisateurs.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("CSS non trouvé pour l'alerte.");
        }
        alert.showAndWait();
    }
}