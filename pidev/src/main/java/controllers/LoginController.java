package controllers;

import entities.Utilisateur;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import services.ServiceUtilisateur;
import utils.PasswordUtils;
import utils.UserSession;
import java.io.IOException;
import java.util.prefs.Preferences;
import utils.GPSClient;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordTextField;
    @FXML private Button btnToggleLoginMdp;
    @FXML private CheckBox rememberMeCheckbox;
    @FXML private Label errorLabel;

    private ServiceUtilisateur su = new ServiceUtilisateur();

    @FXML
    public void initialize() {
        // 1. Synchronisation entre le champ masqué et le champ clair
        if (passwordTextField != null && passwordField != null) {
            passwordTextField.textProperty().bindBidirectional(passwordField.textProperty());
        }

        // 2. --- PERSISTANCE : RÉCUPÉRATION DE L'EMAIL SAUVEGARDÉ ---
        Preferences prefs = Preferences.userRoot().node("com.tripart.auth");
        String savedEmail = prefs.get("remembered_email", "");

        if (!savedEmail.isEmpty()) {
            emailField.setText(savedEmail);
            if (rememberMeCheckbox != null) {
                rememberMeCheckbox.setSelected(true);
            }
        }
    }

    @FXML
    private void toggleLoginPasswordVisibility(ActionEvent event) {
        if (passwordField.isVisible()) {
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            passwordTextField.setVisible(true);
            passwordTextField.setManaged(true);
            btnToggleLoginMdp.setText("🔒");

            passwordTextField.requestFocus();
            passwordTextField.end();
        } else {
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            passwordTextField.setVisible(false);
            passwordTextField.setManaged(false);
            btnToggleLoginMdp.setText("👁");

            passwordField.requestFocus();
            passwordField.end();
        }
    }

    @FXML
    void handleLogin(ActionEvent event) {
        String email = emailField.getText().trim();
        String mdp = passwordField.getText();

        if (email.isEmpty() || mdp.isEmpty()) {
            errorLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        System.out.println("--- Tentative de connexion ---");
        Utilisateur u = su.chercherParEmail(email);

        if (u != null) {
            try {
                boolean match = PasswordUtils.checkPassword(mdp, u.getMdp());

                if (match) {
                    if (u.getStatut() != null && "Inactif".equalsIgnoreCase(u.getStatut())) {
                        errorLabel.setText("Votre compte est suspendu. Contactez l'administrateur.");
                        return;
                    }

                    // --- PERSISTANCE : ENREGISTREMENT OU SUPPRESSION ---
                    Preferences prefs = Preferences.userRoot().node("com.tripart.auth");
                    if (rememberMeCheckbox != null && rememberMeCheckbox.isSelected()) {
                        prefs.put("remembered_email", email);
                    } else {
                        prefs.remove("remembered_email");
                    }

                    // --- GÉOLOCALISATION ---
                    String position = utils.GPSClient.getLocalisation();
                    su.updateDernierePosition(email, position);
                    u.setDerniere_localisation(position);

                    System.out.println("Connexion réussie !");
                    UserSession.setInstance(u);
                    chargerInterfaceGestion(event);

                } else {
                    errorLabel.setText("Mot de passe incorrect.");
                }
            } catch (Exception e) {
                errorLabel.setText("Erreur lors de la vérification de sécurité.");
                e.printStackTrace();
            }
        } else {
            errorLabel.setText("Aucun compte associé à cet email.");
        }
    }

    @FXML
    void handleOuvrirInscription(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Inscription.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("TripArt - Créer un compte");
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            errorLabel.setText("Erreur lors de l'ouverture de l'inscription.");
        }
    }

    @FXML
    private void handleForgotPassword(ActionEvent event) {
        try {
            Parent mdpOublieRoot = FXMLLoader.load(getClass().getResource("/MdpOublie.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(mdpOublieRoot));
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void chargerInterfaceGestion(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/GestionUtilisateurs.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("TripArt - Gestion des Utilisateurs");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Erreur lors du chargement de l'interface.");
        }
    }
}