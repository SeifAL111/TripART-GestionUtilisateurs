package controllers;

import entities.Utilisateur;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.beans.property.SimpleStringProperty;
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
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import services.ServiceUtilisateur;
import utils.UserSession;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

// Imports iText 7
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

public class GestionUserController implements Initializable {

    @FXML private TableView<Utilisateur> usersTable;
    @FXML private TableColumn<Utilisateur, Integer> idCol;
    @FXML private TableColumn<Utilisateur, String> nomCol, prenomCol, emailCol, mdpCol, roleCol, langueCol, statutCol;

    @FXML private Button btnModifier, btnSupprimer, btnAjouter, btnRafraichir, btnStatut;
    @FXML private Button btnExportCSV, btnExportPDF;
    @FXML private Button btnNavDashboard, btnNavUsers;

    @FXML private VBox containerUsers;
    @FXML private Node dashboardView;

    @FXML private TextField searchField;
    @FXML private Label countLabel, syncLabel, brandTitle, pageTitle;
    @FXML private Label adminNameLabel, roleLabel, labelLocalisation;

    @FXML private Label avatarInitial;
    @FXML private Circle avatarCircle;
    @FXML private Button btnTheme;
    @FXML private Pagination pagination;
    @FXML private HBox headerBar;

    private ServiceUtilisateur su = new ServiceUtilisateur();
    private ObservableList<Utilisateur> listeUtilisateurs = FXCollections.observableArrayList();
    private SortedList<Utilisateur> sortedData;

    private final int LIGNES_PAR_PAGE = 10;
    private boolean estAdmin = false;
    private boolean isDarkMode = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        File uploadsDir = new File("uploads");
        if (!uploadsDir.exists()) uploadsDir.mkdirs();

        UserSession session = UserSession.getInstance();
        if (session != null && session.getLoggedUser() != null) {
            Utilisateur actuel = session.getLoggedUser();
            estAdmin = actuel.getRole().equalsIgnoreCase("Admin");

            if (adminNameLabel != null) adminNameLabel.setText(actuel.getPrenom() + " " + actuel.getNom());
            chargerAvatarReel(actuel);
            if (roleLabel != null) roleLabel.setText("Connecté en tant qu'" + actuel.getRole());

            if (labelLocalisation != null) {
                String ville = actuel.getDerniere_localisation();
                labelLocalisation.setText((ville != null && !ville.isEmpty()) ? "📍 " + ville : "📍 Localisation inconnue");
            }
            usersTable.setFocusTraversable(true);

            configurerVisibiliteAdmin();
        }

        configurerColonnesTableau();
        configurerCellulesSpeciales();
        setupSearch();

        usersTable.setRowFactory(tv -> {
            TableRow<Utilisateur> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                // On vérifie le double-clic et que la ligne n'est pas vide
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Utilisateur selectedUser = row.getItem();
                    Utilisateur currentUser = UserSession.getInstance().getLoggedUser();

                    if (currentUser != null) {
                        if (currentUser.getRole().equalsIgnoreCase("Admin") ||
                                selectedUser.getId() == currentUser.getId()) {

                            handleModifier(null); // Ouvre la fenêtre de modification
                        } else {
                            afficherAlerte("Accès Restreint", "Vous n'avez pas l'autorisation de modifier le profil d'un autre utilisateur.");
                        }
                    }
                }
            });
            return row;
        });

        pagination.setPageFactory(this::createPage);
        initialiserEtatBoutons();
        ajouterTooltips();
        rafraichirTableau();
    }


    @FXML
    void handleSwitchToDashboard(ActionEvent event) {
        if (dashboardView != null && containerUsers != null) {
            dashboardView.setVisible(true);
            containerUsers.setVisible(false);
            if (pageTitle != null) pageTitle.setText("Tableau de Bord");
            btnNavDashboard.getStyleClass().add("nav-button-active");
            btnNavUsers.getStyleClass().remove("nav-button-active");
        }
    }

    @FXML
    void handleSwitchToUsers(ActionEvent event) {
        if (dashboardView != null && containerUsers != null) {
            dashboardView.setVisible(false);
            containerUsers.setVisible(true);
            if (pageTitle != null) pageTitle.setText("Gestion des Utilisateurs");
            btnNavUsers.getStyleClass().add("nav-button-active");
            btnNavDashboard.getStyleClass().remove("nav-button-active");
            rafraichirTableau();
        }
    }


    private void configurerColonnesTableau() {
        usersTable.setPlaceholder(new Label("🔍 Aucun voyageur trouvé..."));
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        prenomCol.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        mdpCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMdp()));
        mdpCol.setCellFactory(column -> new TableCell<Utilisateur, String>() {
            private boolean isPasswordVisible = false;
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                } else {
                    setText(isPasswordVisible ? item : "••••••••");
                    setStyle("-fx-font-family: 'monospace'; -fx-cursor: hand; -fx-alignment: CENTER-LEFT;");
                    setTooltip(new Tooltip("Cliquer pour afficher/masquer"));
                    setOnMouseClicked(event -> {
                        isPasswordVisible = !isPasswordVisible;
                        setText(isPasswordVisible ? item : "••••••••");
                    });
                }
            }
        });

        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        langueCol.setCellValueFactory(new PropertyValueFactory<>("langue"));
        statutCol.setCellValueFactory(new PropertyValueFactory<>("statut"));

        idCol.setCellFactory(column -> new TableCell<Utilisateur, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                    getStyleClass().remove("cell-id-bold");
                } else {
                    setText(item.toString());
                    if (!getStyleClass().contains("cell-id-bold")) getStyleClass().add("cell-id-bold");
                }
            }
        });
    }

    private void configurerCellulesSpeciales() {
        statutCol.setCellFactory(column -> new TableCell<Utilisateur, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                getStyleClass().removeAll("status-actif", "status-inactif");
                if (item != null && !empty) {
                    setText(item);
                    getStyleClass().add(item.equalsIgnoreCase("Actif") ? "status-actif" : "status-inactif");
                }
            }
        });
        roleCol.setCellFactory(column -> new TableCell<Utilisateur, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                getStyleClass().removeAll("role-admin", "role-user");
                if (item != null && !empty) {
                    setText(item);
                    getStyleClass().add(item.equalsIgnoreCase("Admin") ? "role-admin" : "role-user");
                }
            }
        });
    }


    @FXML
    void rafraichirTableau() {
        listeUtilisateurs.setAll(su.afficherTout());
        updatePagination();
        syncLabel.setText("Dernière synchro : " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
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
            updatePagination();
        });
        sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(usersTable.comparatorProperty());
    }

    private Node createPage(int pageIndex) {
        int fromIndex = pageIndex * LIGNES_PAR_PAGE;
        int toIndex = Math.min(fromIndex + LIGNES_PAR_PAGE, sortedData.size());
        usersTable.setItems(sortedData.isEmpty() ? FXCollections.observableArrayList() : FXCollections.observableArrayList(sortedData.subList(fromIndex, toIndex)));
        return new VBox();
    }

    private void updatePagination() {
        int count = sortedData.size();
        if (countLabel != null) countLabel.setText("Nombre d'utilisateurs : " + count);
        int pageCount = (int) Math.ceil((double) count / LIGNES_PAR_PAGE);
        pagination.setPageCount(pageCount <= 0 ? 1 : pageCount);
        createPage(pagination.getCurrentPageIndex());
    }

    @FXML
    void handleAjouter(ActionEvent event) {
        if (!estAdmin) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AjoutUtilisateur.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("TripArt - Ajouter un utilisateur");
            stage.showAndWait();
            rafraichirTableau();
            if (DashboardController.getInstance() != null) {
                DashboardController.getInstance().refreshDashboardData(); // Rafraîchit les graphes
            }
        } catch (IOException e) {
            afficherAlerte("Erreur", "Impossible de charger la fenêtre d'ajout.");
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
                stage.setScene(new Scene(root));
                stage.setTitle("TripArt - Modifier l'utilisateur");
                stage.showAndWait();
                if (controller.isSuccess()) {
                    rafraichirTableau();
                    if (DashboardController.getInstance() != null) {
                        DashboardController.getInstance().refreshDashboardData();
                    }
                    Utilisateur actuel = UserSession.getInstance().getLoggedUser();
                    if (actuel != null && actuel.getId() == selected.getId()) {
                        chargerAvatarReel(actuel);
                        adminNameLabel.setText(selected.getPrenom() + " " + selected.getNom());
                    }
                }
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    @FXML
    void handleSupprimer(ActionEvent event) {
        Utilisateur selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null && estAdmin) {
            if (UserSession.getInstance().getLoggedUser().getId() == selected.getId()) {
                afficherAlerte("Erreur", "Vous ne pouvez pas supprimer votre propre compte.");
                return;
            }
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous supprimer l'utilisateur : " + selected.getNom() + " ?", ButtonType.OK, ButtonType.CANCEL);
            alert.setTitle("Confirmation");
            alert.setHeaderText("Suppression");
            appliquerStyleAlerte(alert);
            if (alert.showAndWait().get() == ButtonType.OK) {
                su.supprimer(selected.getId());
                rafraichirTableau();
                afficherSucces("Utilisateur supprimé avec succès.");
            }
        }
        if (DashboardController.getInstance() != null) {
            DashboardController.getInstance().refreshDashboardData();
        }
    }

    @FXML
    void handleChangerStatut(ActionEvent event) {
        Utilisateur selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null && estAdmin) {
            String nouveauStatut = selected.getStatut().equalsIgnoreCase("Actif") ? "Inactif" : "Actif";
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Passer le statut à : " + nouveauStatut + " ?", ButtonType.OK, ButtonType.CANCEL);
            alert.setTitle("Statut");
            alert.setHeaderText("Mise à jour du compte");
            appliquerStyleAlerte(alert);
            if (alert.showAndWait().get() == ButtonType.OK) {
                su.changerStatut(selected.getId(), nouveauStatut);
                rafraichirTableau();
                if (DashboardController.getInstance() != null) {
                    DashboardController.getInstance().refreshDashboardData();
                }
                afficherSucces("Statut mis à jour !");
            }
        }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vraiment vous déconnecter ?", ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle("Déconnexion");
        alert.setHeaderText("Session TripArt");
        appliquerStyleAlerte(alert);
        if (alert.showAndWait().get() == ButtonType.OK) {
            UserSession.getInstance().cleanUserSession();
            try {
                Parent root = FXMLLoader.load(getClass().getResource("/Login.fxml"));
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.show();
            } catch (IOException e) { e.printStackTrace(); }
        }
    }


    @FXML
    void handleExportCSV(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setInitialFileName("utilisateurs_tripart.csv");
        File saveFile = fileChooser.showSaveDialog(usersTable.getScene().getWindow());
        if (saveFile != null) {
            try (PrintWriter writer = new PrintWriter(saveFile)) {
                writer.println("ID;Nom;Prenom;Email;Role;Langue;Statut");
                for (Utilisateur u : listeUtilisateurs) {
                    writer.println(String.format("%d;%s;%s;%s;%s;%s;%s", u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getRole(), u.getLangue(), u.getStatut()));
                }
                afficherSucces("Exportation CSV terminée !");
            } catch (Exception e) { afficherAlerte("Erreur", e.getMessage()); }
        }
    }

    @FXML
    void handleExportPDF(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setInitialFileName("Rapport_Utilisateurs_TripArt.pdf");
        File file = fileChooser.showSaveDialog(usersTable.getScene().getWindow());
        if (file != null) {
            try {
                PdfWriter writer = new PdfWriter(file.getAbsolutePath());
                PdfDocument pdf = new PdfDocument(writer);
                Document document = new Document(pdf);
                document.add(new Paragraph("TRIPART - RAPPORT D'ADMINISTRATION").setBold().setFontSize(20).setFontColor(ColorConstants.BLUE).setTextAlignment(TextAlignment.CENTER));
                Table table = new Table(UnitValue.createPercentArray(new float[]{1, 3, 3, 5, 2, 2, 2})).useAllAvailableWidth();
                String[] headers = {"ID", "Nom", "Prénom", "Email", "Rôle", "Langue", "Statut"};
                for (String h : headers) table.addHeaderCell(new Cell().add(new Paragraph(h).setBold().setFontColor(ColorConstants.WHITE)).setBackgroundColor(ColorConstants.DARK_GRAY));
                for (Utilisateur u : listeUtilisateurs) {
                    table.addCell(String.valueOf(u.getId()));
                    table.addCell(u.getNom());
                    table.addCell(u.getPrenom());
                    table.addCell(u.getEmail());
                    table.addCell(u.getRole());
                    table.addCell(u.getLangue());
                    Cell sCell = new Cell().add(new Paragraph(u.getStatut())).setFontColor(u.getStatut().equalsIgnoreCase("Actif") ? ColorConstants.GREEN : ColorConstants.RED);
                    table.addCell(sCell);
                }
                document.add(table); document.close();
                afficherSucces("Rapport PDF généré !");
            } catch (Exception e) { afficherAlerte("Erreur PDF", e.getMessage()); }
        }
    }


    private void chargerAvatarReel(Utilisateur actuel) {
        if (avatarCircle != null && actuel.getPhotoUrl() != null && !actuel.getPhotoUrl().isEmpty()) {
            File file = new File("uploads/" + actuel.getPhotoUrl());
            if (file.exists()) {
                avatarCircle.setFill(new ImagePattern(new Image(file.toURI().toString())));
                if (avatarInitial != null) avatarInitial.setText("");
                return;
            }
        }
        if (avatarInitial != null && actuel.getPrenom() != null) {
            avatarInitial.setText(actuel.getPrenom().substring(0, 1).toUpperCase());
            avatarCircle.setFill(javafx.scene.paint.Color.web("#3498db"));
        }
    }

    @FXML
    void handleRafraichir(ActionEvent event) {
        RotateTransition rt = new RotateTransition(Duration.millis(500), btnRafraichir);
        rt.setByAngle(360); rt.setInterpolator(Interpolator.LINEAR); rt.play();
        rafraichirTableau();
    }

    @FXML
    private void toggleTheme() {
        Scene scene = btnTheme.getScene();
        String darkTheme = getClass().getResource("/dark-theme.css").toExternalForm();

        if (!isDarkMode) {
            scene.getStylesheets().add(darkTheme);
            btnTheme.setText("☀️");
            if (headerBar != null) {
                headerBar.applyCss();
            }
            isDarkMode = true;
        } else {
            scene.getStylesheets().remove(darkTheme);
            btnTheme.setText("🌙");
            isDarkMode = false;
        }
    }

    private void appliquerStyleAlerte(Alert alert) {
        DialogPane dp = alert.getDialogPane();
        dp.getStylesheets().add(getClass().getResource("/utilisateurs.css").toExternalForm());
        dp.getStyleClass().add("dialog-pane");
    }

    private void afficherSucces(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setTitle("Succès"); alert.setHeaderText(null);
        appliquerStyleAlerte(alert); alert.showAndWait();
    }

    private void afficherAlerte(String titre, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setTitle(titre); alert.setHeaderText(null);
        appliquerStyleAlerte(alert); alert.showAndWait();
    }

    private void configurerVisibiliteAdmin() {
        btnAjouter.setVisible(estAdmin); btnModifier.setVisible(estAdmin);
        btnSupprimer.setVisible(estAdmin); if (btnStatut != null) btnStatut.setVisible(estAdmin);
    }

    private void initialiserEtatBoutons() {
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, n) -> {
            boolean sel = (n != null && estAdmin);
            btnModifier.setDisable(!sel); btnSupprimer.setDisable(!sel);
            if (btnStatut != null) btnStatut.setDisable(!sel);
        });
    }

    private void ajouterTooltips() {
        btnRafraichir.setTooltip(new Tooltip("Actualiser la liste"));
        btnTheme.setTooltip(new Tooltip("Changer le thème"));
        btnExportCSV.setTooltip(new Tooltip("Exporter en CSV"));
        btnExportPDF.setTooltip(new Tooltip("Exporter en PDF"));
        btnStatut.setTooltip(new Tooltip("Activer ou Désactiver un Compte"));

    }
}