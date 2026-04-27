package controllers;

import entities.Utilisateur;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import services.ServiceUtilisateur;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class GestionUserController implements Initializable {

    @FXML private TableView<Utilisateur> usersTable;
    @FXML private TableColumn<Utilisateur, Integer> idCol;
    @FXML private TableColumn<Utilisateur, String> nomCol;
    @FXML private TableColumn<Utilisateur, String> prenomCol;
    @FXML private TableColumn<Utilisateur, String> emailCol;
    @FXML private TableColumn<Utilisateur, String> roleCol;
    @FXML private TableColumn<Utilisateur, String> langueCol;

    @FXML private Button btnModifier, btnSupprimer, btnAjouter, btnRafraichir, btnExport;
    @FXML private TextField searchField;
    @FXML private Label countLabel, syncLabel, brandTitle;
    @FXML private Pagination pagination;

    private ServiceUtilisateur su = new ServiceUtilisateur();
    private ObservableList<Utilisateur> listeUtilisateurs = FXCollections.observableArrayList();
    private SortedList<Utilisateur> sortedData;

    // Paramètre de pagination
    private final int LIGNES_PAR_PAGE = 10;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // 1. Configuration visuelle
        usersTable.setPlaceholder(new Label("🔍 Aucun voyageur trouvé..."));

        // 2. Liaison des colonnes
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        prenomCol.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        langueCol.setCellValueFactory(new PropertyValueFactory<>("langue"));

        // 3. Setup de la recherche et de la pagination
        setupSearch();
        pagination.setPageFactory(this::createPage);

        // 4. Gestion de l'état des boutons
        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newSelection) -> {
            boolean selectionExiste = (newSelection != null);
            btnModifier.setDisable(!selectionExiste);
            btnSupprimer.setDisable(!selectionExiste);
        });

        // 5. Double-clic pour modifier
        usersTable.setRowFactory(tv -> {
            TableRow<Utilisateur> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    handleModifier(null);
                }
            });
            return row;
        });

        // 6. Styles et chargement initial
        if (brandTitle != null) brandTitle.getStyleClass().add("brand-title");

        rafraichirTableau();

        Platform.runLater(() -> {
            if (usersTable.getScene() != null) {
                usersTable.getScene().getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            }
        });
    }

    // Crée le contenu d'une page spécifique
    private Node createPage(int pageIndex) {
        int fromIndex = pageIndex * LIGNES_PAR_PAGE;
        int toIndex = Math.min(fromIndex + LIGNES_PAR_PAGE, sortedData.size());

        if (sortedData.isEmpty()) {
            usersTable.setItems(FXCollections.observableArrayList());
        } else {
            usersTable.setItems(FXCollections.observableArrayList(sortedData.subList(fromIndex, toIndex)));
        }
        return new VBox(); // On retourne un conteneur vide pour ne pas perturber le layout
    }

    private void updatePagination() {
        int count = sortedData.size();
        if (countLabel != null) countLabel.setText("Nombre d'utilisateurs : " + count);

        int pageCount = (int) Math.ceil((double) count / LIGNES_PAR_PAGE);
        pagination.setPageCount(pageCount <= 0 ? 1 : pageCount);

        // Rafraîchir la vue actuelle
        createPage(pagination.getCurrentPageIndex());
    }

    public void setupSearch() {
        FilteredList<Utilisateur> filteredData = new FilteredList<>(listeUtilisateurs, p -> true);
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(user -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String filter = newValue.toLowerCase();
                return user.getNom().toLowerCase().contains(filter) ||
                        user.getPrenom().toLowerCase().contains(filter) ||
                        user.getEmail().toLowerCase().contains(filter);
            });
            pagination.setCurrentPageIndex(0); // Retour à la page 1 si on recherche
            updatePagination();
        });

        sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(usersTable.comparatorProperty());
    }

    @FXML
    void rafraichirTableau() {
        List<Utilisateur> listeUsers = su.afficherTout();
        listeUtilisateurs.setAll(listeUsers);
        updatePagination();

        syncLabel.setText("Dernière synchro : " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    @FXML
    void handleRafraichir(ActionEvent event) {
        rafraichirTableau();
        usersTable.getSelectionModel().clearSelection();
    }
    @FXML
    void handleAjouter(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AjoutUtilisateur.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("TripArt - Ajouter un Utilisateur");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            rafraichirTableau();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleModifier(ActionEvent event) {
        Utilisateur selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ModifierUtilisateur.fxml"));
                Parent root = loader.load();
                ModifierUtilisateurController controller = loader.getController();
                controller.chargerDonnees(selected);

                Stage stage = new Stage();
                stage.setTitle("TripArt - Modifier l'utilisateur");
                stage.setScene(new Scene(root));
                stage.showAndWait();

                if (controller.isSuccess()) {
                    rafraichirTableau();
                    afficherSucces("Utilisateur modifié !");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    void handleSupprimer(ActionEvent event) {
        Utilisateur selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer " + selected.getNom() + " ?", ButtonType.OK, ButtonType.CANCEL);
            confirmation.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    su.supprimer(selected.getId());
                    rafraichirTableau();
                    afficherSucces("Utilisateur supprimé !");
                }
            });
        }
    }

    @FXML
    void handleExportCSV(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setInitialFileName("utilisateurs_tripart.csv");
        File saveFile = fileChooser.showSaveDialog(btnExport.getScene().getWindow());

        if (saveFile != null) {
            try (PrintWriter writer = new PrintWriter(saveFile)) {
                writer.println("ID;Nom;Prenom;Email;Role;Langue");
                for (Utilisateur u : listeUtilisateurs) { // On exporte toute la liste, pas juste la page
                    writer.println(String.format("%d;%s;%s;%s;%s;%s", u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getRole(), u.getLangue()));
                }
                afficherSucces("Exportation réussie !");
            } catch (Exception e) {
                afficherAlerte("Erreur", "Fichier impossible à générer.");
            }
        }
    }

    private void afficherSucces(String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(message);
        a.show();
    }

    private void afficherAlerte(String titre, String message) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(titre);
        a.setContentText(message);
        a.show();
    }
}