package controllers;

import entities.Utilisateur;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import services.ServiceUtilisateur;
import javafx.scene.control.Alert;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;

public class AjoutUtilisateurController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private ComboBox<String> langueCombo;

    private ServiceUtilisateur su = new ServiceUtilisateur();

    private boolean success = false;

    @FXML
    public void initialize() {
        roleCombo.setItems(FXCollections.observableArrayList("Admin", "User"));
        langueCombo.setItems(FXCollections.observableArrayList("Français", "Anglais", "Arabe"));

        roleCombo.getSelectionModel().select("User");
        langueCombo.getSelectionModel().select("Français");
    }

    public boolean isSuccess() {
        return success;
    }

    private boolean isInputValid() {
        StringBuilder errorMessage = new StringBuilder();

        if (nomField.getText() == null || nomField.getText().trim().isEmpty()) {
            errorMessage.append("Nom invalide !\n");
        }
        if (prenomField.getText() == null || prenomField.getText().trim().isEmpty()) {
            errorMessage.append("Prénom invalide !\n");
        }

        String emailRegEx = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-z]{2,}$";
        if (emailField.getText() == null || !emailField.getText().matches(emailRegEx)) {
            errorMessage.append("Email invalide (ex: exemple@mail.com) !\n");
        }

        if (roleCombo.getValue() == null) {
            errorMessage.append("Veuillez choisir un rôle !\n");
        }

        if (langueCombo.getValue() == null) {
            errorMessage.append("Veuillez choisir une langue !\n");
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur de saisie");
            alert.setHeaderText("Champs incorrects ou manquants");
            alert.setContentText(errorMessage.toString());
            alert.showAndWait();
            return false;
        }
    }

    @FXML
    void handleEnregistrer() {
        if (isInputValid()) {
            Utilisateur u = new Utilisateur(
                    nomField.getText(),
                    prenomField.getText(),
                    emailField.getText(),
                    "123456",
                    roleCombo.getValue(),
                    langueCombo.getValue()
            );

            su.ajouter(u);

            // ON VALIDE LE SUCCÈS ICI
            this.success = true;

            System.out.println("Utilisateur ajouté avec succès : " + u.getNom());
            fermerFenetre();
        }
    }

    @FXML
    void handleAnnuler() {
        fermerFenetre();
    }

    private void fermerFenetre() {
        Stage stage = (Stage) nomField.getScene().getWindow();
        stage.close();
    }
}