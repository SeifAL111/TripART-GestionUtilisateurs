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
import utils.PasswordUtils;
import utils.ValidationUtils;
import utils.UserSession; // Importation de la session

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class ModifierUtilisateurController {

    @FXML private TextField nomField, prenomField, emailField, telephoneField;
    @FXML private PasswordField mdpField, confirmMdpField;
    @FXML private ComboBox<String> roleCombo, langueCombo, statutCombo;

    @FXML private ProgressBar passwordStrengthBar;
    @FXML private Label strengthLabel;

    @FXML private Circle cercleApercu;
    private File imageSelectionnee;
    private String nomFichierFinal = "";

    private ServiceUtilisateur su = new ServiceUtilisateur();
    private Utilisateur utilisateurEnCours;
    private boolean success = false;

    // Variables pour stocker les valeurs originales au cas où un non-admin tenterait de tricher
    private String originalRole;
    private String originalStatut;

    @FXML
    public void initialize() {
        roleCombo.setItems(FXCollections.observableArrayList("Admin", "User"));
        langueCombo.setItems(FXCollections.observableArrayList("Français", "Anglais", "Arabe"));

        if (statutCombo != null) {
            statutCombo.setItems(FXCollections.observableArrayList("Actif", "Inactif"));
        }

        if (mdpField != null) {
            mdpField.textProperty().addListener((obs, oldV, newV) -> {
                PasswordUtils.updateStrengthIndicator(newV, passwordStrengthBar, strengthLabel);
            });
        }
    }

    public void chargerDonnees(Utilisateur u) {
        this.utilisateurEnCours = u;

        // Sauvegarde des valeurs originales pour la sécurité
        this.originalRole = u.getRole();
        this.originalStatut = u.getStatut();

        nomField.setText(u.getNom());
        prenomField.setText(u.getPrenom());
        emailField.setText(u.getEmail());

        if (telephoneField != null) {
            telephoneField.setText(u.getTelephone());
        }

        if (mdpField != null) {
            mdpField.setText(u.getMdp());
        }

        roleCombo.setValue(u.getRole());
        langueCombo.setValue(u.getLangue());

        if (statutCombo != null) {
            statutCombo.setValue(u.getStatut());
        }

        // --- SÉCURITÉ : RESTRICTION DES DROITS ---
        Utilisateur loggedUser = UserSession.getInstance().getLoggedUser();
        if (loggedUser != null && !loggedUser.getRole().equalsIgnoreCase("Admin")) {
            // Si l'utilisateur connecté n'est pas Admin, il ne peut pas changer le rôle ni le statut
            roleCombo.setDisable(true);
            if (statutCombo != null) {
                statutCombo.setDisable(true);
            }

            // Ajout d'un message d'explication au survol
            Tooltip restrictedTip = new Tooltip("Seul un administrateur peut modifier ces paramètres.");
            roleCombo.setTooltip(restrictedTip);
            if (statutCombo != null) statutCombo.setTooltip(restrictedTip);
        }

        // --- CHARGEMENT DE L'AVATAR EXISTANT ---
        this.nomFichierFinal = u.getPhotoUrl();
        if (cercleApercu != null && u.getPhotoUrl() != null && !u.getPhotoUrl().isEmpty()) {
            File file = new File("uploads/" + u.getPhotoUrl());
            if (file.exists()) {
                Image img = new Image(file.toURI().toString());
                cercleApercu.setFill(new ImagePattern(img));
            }
        }
    }

    @FXML
    void handleEnregistrer() {
        if (isInputValid()) {
            String mdpSaisi = mdpField.getText();
            Utilisateur loggedUser = UserSession.getInstance().getLoggedUser();

            // 1. Gestion du mot de passe (Hachage seulement si modifié)
            if (!mdpSaisi.equals(utilisateurEnCours.getMdp())) {
                utilisateurEnCours.setMdp(PasswordUtils.hashPassword(mdpSaisi));
            }

            // 2. Gestion de l'image physique
            if (imageSelectionnee != null) {
                try {
                    File dossier = new File("uploads");
                    if (!dossier.exists()) dossier.mkdirs();
                    File destination = new File("uploads/" + nomFichierFinal);
                    Files.copy(imageSelectionnee.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    utilisateurEnCours.setPhotoUrl(nomFichierFinal);
                } catch (Exception e) {
                    System.err.println("Erreur sauvegarde image : " + e.getMessage());
                }
            }

            // 3. Mise à jour de l'objet avec sécurité sur le rôle et le statut
            utilisateurEnCours.setNom(capitalize(nomField.getText().trim()));
            utilisateurEnCours.setPrenom(capitalize(prenomField.getText().trim()));
            utilisateurEnCours.setEmail(emailField.getText().trim());
            utilisateurEnCours.setTelephone(telephoneField.getText().trim());
            utilisateurEnCours.setLangue(langueCombo.getValue());

            // Appliquer le rôle et statut SEULEMENT si c'est un admin
            if (loggedUser != null && loggedUser.getRole().equalsIgnoreCase("Admin")) {
                utilisateurEnCours.setRole(roleCombo.getValue());
                if (statutCombo != null) utilisateurEnCours.setStatut(statutCombo.getValue());
            } else {
                // Pour un utilisateur normal, on force le maintien des valeurs d'origine
                utilisateurEnCours.setRole(originalRole);
                utilisateurEnCours.setStatut(originalStatut);
            }

            // 4. Update SQL
            su.modifier(utilisateurEnCours);

            // 5. Synchronisation de la Session si l'utilisateur modifie son propre profil
            if (loggedUser != null && loggedUser.getId() == utilisateurEnCours.getId()) {
                UserSession.getInstance().setInstance(utilisateurEnCours);
            }

            afficherSucces("Le profil de " + utilisateurEnCours.getNom() + " a été mis à jour !");
            this.success = true;
            fermer();
        }
    }

    // ... (Le reste de vos méthodes : handleChoisirPhoto, isInputValid, etc., reste identique) ...

    @FXML
    void handleChoisirPhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("TripArt - Modifier la photo de profil");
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

        if (telephoneField.getText() == null || !telephoneField.getText().matches("^\\+?[0-9]{8,15}$")) {
            errorMessage.append("• Le numéro de téléphone est invalide (ex: +216XXXXXXXX)\n");
        }

        String mdpSaisi = mdpField.getText();
        String confirmSaisi = confirmMdpField.getText();
        if (mdpSaisi != null && !mdpSaisi.isEmpty() && !mdpSaisi.equals(utilisateurEnCours.getMdp())) {
            if (!ValidationUtils.estMotDePasseFort(mdpSaisi)) {
                errorMessage.append("• Le nouveau mot de passe est trop faible.\n");
            }
            if (!mdpSaisi.equals(confirmSaisi)) {
                errorMessage.append("• Les mots de passe ne correspondent pas.\n");
            }
        }

        if (errorMessage.length() == 0) return true;
        else {
            afficherAlerte("Erreur de modification", errorMessage.toString());
            return false;
        }
    }

    private void appliquerStyleAlerte(Alert alert) {
        DialogPane dialogPane = alert.getDialogPane();
        try {
            String css = getClass().getResource("/utilisateurs.css").toExternalForm();
            dialogPane.getStylesheets().add(css);
        } catch (Exception e) {}
        dialogPane.getStyleClass().add("dialog-pane");
        dialogPane.setMinHeight(Region.USE_PREF_SIZE);
    }

    private void afficherAlerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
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

    public boolean isSuccess() { return success; }
    @FXML void handleAnnuler() { fermer(); }
    private void fermer() { ((Stage) nomField.getScene().getWindow()).close(); }
}