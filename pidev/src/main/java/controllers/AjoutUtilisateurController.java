package controllers;

import entities.Utilisateur;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import services.ServiceUtilisateur;
import utils.ValidationUtils;
import utils.PasswordUtils;
import utils.SmsService;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class AjoutUtilisateurController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private PasswordField mdpField,confirmMdpField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private ComboBox<String> langueCombo;
    @FXML private ComboBox<String> statutCombo;

    @FXML private ProgressBar passwordStrengthBar;
    @FXML private Label strengthLabel;

    @FXML private Circle cercleApercu;
    private File imageSelectionnee;
    private String nomFichierFinal = "";

    private ServiceUtilisateur su = new ServiceUtilisateur();
    private boolean success = false;

    @FXML
    public void initialize() {
        roleCombo.setItems(FXCollections.observableArrayList("Admin", "User"));
        langueCombo.setItems(FXCollections.observableArrayList("Français", "Anglais", "Arabe"));
        statutCombo.setItems(FXCollections.observableArrayList("Actif", "Inactif"));

        roleCombo.getSelectionModel().select("User");
        langueCombo.getSelectionModel().select("Français");
        statutCombo.getSelectionModel().select("Actif");

        if (cercleApercu != null) {
            cercleApercu.setFill(javafx.scene.paint.Color.web("#3498db"));
        }

        // Écouteur maintenu pour la barre de progression
        mdpField.textProperty().addListener((observable, oldValue, newValue) -> {
            PasswordUtils.updateStrengthIndicator(newValue, passwordStrengthBar, strengthLabel);
        });
    }

    @FXML
    void handleChoisirPhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("TripArt - Choisir une photo de profil");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));

        File selectedFile = fc.showOpenDialog(nomField.getScene().getWindow());

        if (selectedFile != null) {
            imageSelectionnee = selectedFile;
            nomFichierFinal = System.currentTimeMillis() + "_" + selectedFile.getName();

            Image img = new Image(selectedFile.toURI().toString());
            if (cercleApercu != null) {
                cercleApercu.setFill(new ImagePattern(img));
            }
        }
    }

    @FXML
    void handleEnregistrer() {
        if (isInputValid()) {
            String telSaisi = telephoneField.getText().trim();
            // Vérification de l'email unique
            if (su.emailExiste(emailField.getText().trim())) {
                afficherAlerte("Erreur", "Cet email est déjà utilisé par un autre voyageur.");
                return;
            }
            if (su.telephoneExiste(telSaisi)) {
                afficherAlerte("Erreur", "Ce numéro de téléphone est déjà lié à un autre compte.");
                return;
            }

            // Vérification de la force du mot de passe
            if (!ValidationUtils.estMotDePasseFort(mdpField.getText())) {
                afficherAlerte("Sécurité du mot de passe",
                        "Le mot de passe est trop faible. Il doit contenir au moins 8 caractères, " +
                                "une majuscule, un chiffre et un caractère spécial.");
                return;
            }

            // Gestion des uploads
            if (imageSelectionnee != null) {
                try {
                    File dossierUploads = new File("uploads");
                    if (!dossierUploads.exists()) dossierUploads.mkdirs();

                    File destination = new File("uploads/" + nomFichierFinal);
                    Files.copy(imageSelectionnee.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
                } catch (Exception e) {
                    System.err.println("Erreur transfert image : " + e.getMessage());
                }
            }

            String mdpHache = PasswordUtils.hashPassword(mdpField.getText());

            // Création de l'utilisateur
            Utilisateur u = new Utilisateur(
                    capitalize(nomField.getText().trim()),
                    capitalize(prenomField.getText().trim()),
                    emailField.getText().trim(),
                    mdpHache,
                    roleCombo.getValue(),
                    langueCombo.getValue(),
                    statutCombo.getValue(),
                    nomFichierFinal,
                    telephoneField.getText().trim()
            );

            try {
                su.ajouter(u);
                this.success = true;

                // Envoi SMS maintenu
                SmsService.envoyerSMS(u.getTelephone(), "Bienvenue sur TripArt " + u.getPrenom() + " ! Votre compte a été créé avec succès.");

                afficherSucces("L'utilisateur " + u.getPrenom() + " a été ajouté avec succès !");
                fermerFenetre();
            } catch (Exception e) {
                afficherAlerte("Erreur", "Échec de l'ajout en base de données.");
                e.printStackTrace();
            }
        }
    }

    // Contrôles de saisie avec EMAIL STRICT (Format exemple@mail.com)
    private boolean isInputValid() {
        StringBuilder errorMessage = new StringBuilder();

        if (nomField.getText() == null || nomField.getText().trim().length() < 3)
            errorMessage.append("• Le nom est trop court (min 3 car.)\n");

        if (prenomField.getText() == null || prenomField.getText().trim().length() < 3)
            errorMessage.append("• Le prénom est trop court (min 3 car.)\n");

        // VALIDATION EMAIL STRICT (Force l'extension à 3 lettres minimum pour éviter .cm au lieu de .com)
        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[a-z]{3,}$";
        if (emailField.getText() == null || !emailField.getText().matches(emailRegex)) {
            errorMessage.append("• Format d'email invalide (ex: exemple@mail.com)\n");
        }

        if (telephoneField.getText() == null || !telephoneField.getText().matches("^\\+?[0-9]{8,15}$"))
            errorMessage.append("• Le numéro de téléphone est invalide (ex: +216XXXXXXXX)\n");

        if (!ValidationUtils.estMotDePasseFort(mdpField.getText())) {
            errorMessage.append("• Mot de passe trop faible (Majuscule, chiffre, symbole requis)\n");
        } else if (!mdpField.getText().equals(confirmMdpField.getText())) {
            errorMessage.append("• Les mots de passe ne correspondent pas\n");
        }

        if (statutCombo.getValue() == null)
            errorMessage.append("• Veuillez sélectionner un statut (Actif/Inactif)\n");

        if (errorMessage.length() == 0) {
            return true;
        } else {
            afficherAlerte("Erreur de saisie", errorMessage.toString());
            return false;
        }
    }

    // Système d'alertes avec restauration du design CSS TripArt
    private void appliquerStyleAlerte(Alert alert) {
        DialogPane dialogPane = alert.getDialogPane();
        try {
            String css = getClass().getResource("/utilisateurs.css").toExternalForm();
            dialogPane.getStylesheets().add(css);
        } catch (Exception e) {
            System.err.println("CSS non trouvé");
        }
        dialogPane.getStyleClass().add("dialog-pane");
        dialogPane.setMinHeight(Region.USE_PREF_SIZE);
    }

    private void afficherAlerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(titre.equalsIgnoreCase("Erreur de saisie") ? "Veuillez corriger :" : null);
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

    @FXML void handleAnnuler() { fermerFenetre(); }

    private void fermerFenetre() {
        Stage stage = (Stage) nomField.getScene().getWindow();
        stage.close();
    }

    public boolean isSuccess() { return success; }
}