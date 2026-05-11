package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;

import services.ServiceUtilisateur;

public class MdpOublieController {

    @FXML
    private TextField emailResetField;

    @FXML
    private Button btnEnvoyerCode;

    // Instanciation du service pour accéder à la base Oracle
    private final ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur();

    @FXML
    private void handleSendCode(ActionEvent event) {
        String email = emailResetField.getText().trim();

        if (email.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Champ vide", "Veuillez entrer votre adresse email.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showAlert(Alert.AlertType.ERROR, "Format invalide", "L'adresse email n'est pas valide.");
            return;
        }

        if (serviceUtilisateur.emailExiste(email)) {
            // 1. On génère et on enregistre le code dans la base de données
            String codeGenere = serviceUtilisateur.genererEtEnregistrerCode(email);

            // --- NOUVEAU : AFFICHAGE DANS LA CONSOLE (DEBUG) ---
            System.out.println("==============================================");
            System.out.println("🚀 TRIPART - SIMULATION ENVOI EMAIL");
            System.out.println("Destinataire : " + email);
            System.err.println("CODE DE TEST : " + codeGenere);
            System.out.println("==============================================");

            // 2. On informe l'utilisateur
            showAlert(Alert.AlertType.INFORMATION, "Code envoyé",
                    "Un code de vérification a été généré.\nVérifiez votre console IDE pour le récupérer.");

            // 3. Redirection vers la page de saisie du code
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/VerifCode.fxml"));
                Parent root = loader.load();

                // On passe l'email au contrôleur suivant pour savoir qui on vérifie
                VerifCodeController controller = loader.getController();
                controller.setUserEmail(email);

                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page de vérification.");
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Utilisateur inconnu", "Aucun compte associé à cet email.");
        }
    }

    /**
     * Retourne à la fenêtre de connexion
     */
    @FXML
    private void handleBackToLogin(ActionEvent event) {
        try {
            // Chargement de la page de login (vérifiez que le chemin /Login.fxml est correct)
            Parent root = FXMLLoader.load(getClass().getResource("/Login.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de la page de connexion : " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Erreur de navigation", "Impossible de retourner à la page de connexion.");
        }
    }

    /**
     * Utilitaire pour afficher des alertes JavaFX stylisées
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        // Application de votre feuille de style CSS
        try {
            alert.getDialogPane().getStylesheets().add(getClass().getResource("/utilisateurs.css").toExternalForm());
        } catch (NullPointerException e) {
            System.err.println("Fichier utilisateurs.css non trouvé pour l'alerte.");
        }

        alert.showAndWait();
    }
}