package controllers;

import entities.Utilisateur;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import services.ServiceUtilisateur;

public class ModifierUtilisateurController {

    @FXML private TextField nomField, prenomField, emailField;
    @FXML private ComboBox<String> roleCombo, langueCombo;

    private ServiceUtilisateur su = new ServiceUtilisateur();
    private Utilisateur utilisateurEnCours;
    private boolean success = false;

    @FXML
    public void initialize() {
        roleCombo.setItems(FXCollections.observableArrayList("Admin", "User"));
        langueCombo.setItems(FXCollections.observableArrayList("Français", "Anglais", "Arabe"));
    }

    public void chargerDonnees(Utilisateur u) {
        this.utilisateurEnCours = u;
        nomField.setText(u.getNom());
        prenomField.setText(u.getPrenom());
        emailField.setText(u.getEmail());
        roleCombo.setValue(u.getRole());
        langueCombo.setValue(u.getLangue());
    }

    // Méthode de validation identique à l'ajout pour la cohérence
    private boolean isInputValid() {
        StringBuilder errorMessage = new StringBuilder();

        if (nomField.getText() == null || nomField.getText().trim().isEmpty()) {
            errorMessage.append("Nom invalide !\n");
        }
        if (prenomField.getText() == null || prenomField.getText().trim().isEmpty()) {
            errorMessage.append("Prénom invalide !\n");
        }

        // Validation Email (format standard)
        String emailRegEx = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-z]{2,}$";
        if (emailField.getText() == null || !emailField.getText().matches(emailRegEx)) {
            errorMessage.append("Email invalide (ex: exemple@mail.com) !\n");
        }

        if (roleCombo.getValue() == null) {
            errorMessage.append("Veuillez choisir un rôle !\n");
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur de modification");
            alert.setHeaderText("Données incorrectes");
            alert.setContentText(errorMessage.toString());
            alert.showAndWait();
            return false;
        }
    }

    public boolean isSuccess() {
        return success;
    }

    @FXML
    void handleEnregistrer() {
        // On vérifie d'abord si les modifications sont valides
        if (isInputValid()) {
            utilisateurEnCours.setNom(nomField.getText());
            utilisateurEnCours.setPrenom(prenomField.getText());
            utilisateurEnCours.setEmail(emailField.getText());
            utilisateurEnCours.setRole(roleCombo.getValue());
            utilisateurEnCours.setLangue(langueCombo.getValue());

            su.modifier(utilisateurEnCours);
            System.out.println("Utilisateur " + utilisateurEnCours.getNom() + " modifié avec succès.");
            this.success = true;

            fermer();
        }
    }

    @FXML void handleAnnuler() { fermer(); }

    private void fermer() {
        ((Stage) nomField.getScene().getWindow()).close();
    }
}