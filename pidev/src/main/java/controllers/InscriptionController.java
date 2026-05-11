package controllers;

import entities.Utilisateur;
import services.ServiceUtilisateur;
import utils.PasswordUtils;
import utils.ValidationUtils;
import utils.SmsService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class InscriptionController implements Initializable {

    @FXML private TextField nomField, prenomField, emailField, telephoneField;
    @FXML private PasswordField mdpField, confirmMdpField;
    @FXML private TextField mdpTextField, confirmMdpTextField;
    @FXML private ComboBox<String> langueCombo, roleCombo, statutCombo;
    @FXML private CheckBox conditionsCheck;
    @FXML private ProgressBar passwordStrengthBar;
    @FXML private Label strengthLabel;

    @FXML private Button btnToggleMdp;
    @FXML private Button btnToggleConfirmMdp;

    private final ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        langueCombo.getItems().addAll("Français", "Anglais", "Arabe");
        langueCombo.setValue("Français");

        roleCombo.getItems().addAll("User", "Admin");
        roleCombo.setValue("User");

        statutCombo.getItems().addAll("Actif", "Inactif");
        statutCombo.setValue("Actif");

        // --- SYNCHRONISATION OEIL ---
        if (mdpTextField != null && mdpField != null) {
            mdpTextField.textProperty().bindBidirectional(mdpField.textProperty());
        }
        if (confirmMdpTextField != null && confirmMdpField != null) {
            confirmMdpTextField.textProperty().bindBidirectional(confirmMdpField.textProperty());
        }

        // Écouteur en temps réel pour la barre de force
        mdpField.textProperty().addListener((observable, oldValue, newValue) -> {
            PasswordUtils.updateStrengthIndicator(newValue, passwordStrengthBar, strengthLabel);
        });
    }

    @FXML
    private void toggleMdp() {
        toggleVisibility(mdpField, mdpTextField, btnToggleMdp);
    }

    @FXML
    private void toggleConfirmMdp() {
        toggleVisibility(confirmMdpField, confirmMdpTextField, btnToggleConfirmMdp);
    }

    private void toggleVisibility(PasswordField pf, TextField tf, Button btn) {
        if (pf.isVisible()) {
            // Passage en mode texte clair
            pf.setVisible(false); pf.setManaged(false);
            tf.setVisible(true); tf.setManaged(true);

            // Icône Œil barré ou Cadenas ouvert (Unicode ou Image)
            btn.setText("🔒");

            tf.requestFocus(); tf.end();
        } else {
            // Passage en mode masqué
            tf.setVisible(false); tf.setManaged(false);
            pf.setVisible(true); pf.setManaged(true);

            // Icône Œil ouvert (Unicode ou Image)
            btn.setText("👁");

            pf.requestFocus(); pf.end();
        }
    }

    @FXML
    private void handleInscription(ActionEvent event) {
        if (isInputValid()) {
            String telSaisi = (telephoneField.getText() == null) ? "" : telephoneField.getText().trim();
            String mdpHache = PasswordUtils.hashPassword(mdpField.getText());

            Utilisateur nouveau = new Utilisateur(
                    0,
                    capitalize(nomField.getText().trim()),
                    capitalize(prenomField.getText().trim()),
                    emailField.getText().trim(),
                    mdpHache,
                    roleCombo.getValue(),
                    langueCombo.getValue(),
                    statutCombo.getValue(),
                    "",
                    "Non définie",
                    telSaisi
            );

            try {
                serviceUtilisateur.ajouter(nouveau);

                if (!telSaisi.isEmpty()) {
                    SmsService.envoyerSMS(telSaisi, "Bienvenue sur TripArt " + nouveau.getPrenom() + " !");
                }

                afficherSucces("Compte créé avec succès !");
                handleRetourLogin(event);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private boolean isInputValid() {
        StringBuilder errorMessage = new StringBuilder();

        if (nomField.getText() == null || nomField.getText().trim().length() < 3)
            errorMessage.append("• Le nom est trop court (min 3 car.)\n");

        if (prenomField.getText() == null || prenomField.getText().trim().length() < 3)
            errorMessage.append("• Le prénom est trop court (min 3 car.)\n");

        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[a-z]{3,}$";
        if (emailField.getText() == null || !emailField.getText().matches(emailRegex)) {
            errorMessage.append("• Format d'email invalide (ex: exemple@mail.com)\n");
        }

        if (telephoneField.getText() == null || !telephoneField.getText().matches("^\\+?[0-9]{8,15}$"))
            errorMessage.append("• Le numéro de téléphone est invalide (ex: +216XXXXXXXX)\n");

        if (!ValidationUtils.estMotDePasseFort(mdpField.getText()))
            errorMessage.append("• Le mot de passe est trop faible (Majuscule, chiffre et symbole requis)\n");

        if (!mdpField.getText().equals(confirmMdpField.getText()))
            errorMessage.append("• Les mots de passe ne correspondent pas\n");

        if (serviceUtilisateur.emailExiste(emailField.getText().trim()))
            errorMessage.append("• Cet email est déjà utilisé par un autre voyageur\n");

        if (!conditionsCheck.isSelected())
            errorMessage.append("• Vous devez accepter les conditions d'utilisation\n");

        if (errorMessage.length() == 0) return true;

        afficherAlerte("Erreur de saisie", errorMessage.toString());
        return false;
    }

    private void appliquerStyleAlerte(Alert alert) {
        DialogPane dialogPane = alert.getDialogPane();
        try {
            String css = getClass().getResource("/utilisateurs.css").toExternalForm();
            dialogPane.getStylesheets().add(css);
        } catch (Exception e) {
            System.err.println("Fichier CSS non trouvé");
        }
        dialogPane.getStyleClass().add("dialog-pane");
        dialogPane.setMinHeight(Region.USE_PREF_SIZE);
    }

    private void afficherAlerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(titre.equals("Erreur de saisie") ? "Veuillez corriger les points suivants :" : null);
        alert.setContentText(message);
        appliquerStyleAlerte(alert);
        alert.showAndWait();
    }

    private void afficherSucces(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        appliquerStyleAlerte(alert);
        alert.showAndWait();
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    @FXML
    private void handleRetourLogin(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Login.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}