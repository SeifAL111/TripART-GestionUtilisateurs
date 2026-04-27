package controllers;

import entites.Hebergement;
import entites.ReservationHebergement;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import services.ServiceHebergement;
import services.ServiceReservationHebergement;
import tools.AnimationsUtil;

import java.io.File;
import java.net.URL;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.fxml.FXML;
import main.MainFX;
import tools.I18n;


public class FrontOfficeController implements Initializable{

    @FXML
    private void switchToFrench() {
       I18n.setLocale(I18n.FR);
       MainFX.reloadCurrentScene();
    }

    @FXML
    private void switchToEnglish() {
      I18n.setLocale(I18n.EN);
      MainFX.reloadCurrentScene();
    }

    @FXML
    private void switchToArabic() {
        I18n.setLocale(I18n.AR);
        MainFX.reloadCurrentScene();
    }
    @FXML
    private BorderPane rootPane;

    @FXML
    private TextField tfRecherche;
    @FXML
    private ComboBox<String> cbTypeFilter;
    @FXML
    private Slider sliderBudget;
    @FXML
    private Label lblBudgetValue;
    @FXML
    private Spinner<Integer> spCapaciteMin;
    @FXML
    private CheckBox chkDisponibleOnly;
    @FXML
    private ComboBox<String> cbSort;

    @FXML
    private FlowPane flowCards;

    @FXML
    private TableView<Hebergement> tableHebergements;
    @FXML
    private TableColumn<Hebergement, Integer> colId;
    @FXML
    private TableColumn<Hebergement, String> colNom;
    @FXML
    private TableColumn<Hebergement, String> colType;
    @FXML
    private TableColumn<Hebergement, Double> colPrix;
    @FXML
    private TableColumn<Hebergement, Integer> colCapacite;
    @FXML
    private TableColumn<Hebergement, String> colDisponibilite;

    @FXML
    private TextField tfId;
    @FXML
    private TextField tfNom;
    @FXML
    private ComboBox<String> cbType;
    @FXML
    private TextField tfAdresse;
    @FXML
    private TextField tfPrix;
    @FXML
    private Spinner<Integer> spCapacite;
    @FXML
    private CheckBox chkDisponible;
    @FXML
    private TextArea taDescription;
    @FXML
    private TextArea taServices;
    @FXML
    private TextField tfImagePath;
    @FXML
    private ImageView imagePreview;

    @FXML
    private Label lblStatsTotal;
    @FXML
    private Label lblStatsDisponibles;
    @FXML
    private Label lblStatsMoyenne;
    @FXML
    private Label lblStatus;

    @FXML
    private ComboBox<Hebergement> cbReservationHebergement;
    @FXML
    private DatePicker dpDateDebut;
    @FXML
    private DatePicker dpDateFin;
    @FXML
    private Spinner<Integer> spNbPersonnes;
    @FXML
    private ComboBox<String> cbReservationStatut;
    @FXML
    private Label lblPrixEstime;

    @FXML
    private TableView<ReservationHebergement> tableReservations;
    @FXML
    private TableColumn<ReservationHebergement, Integer> colResId;
    @FXML
    private TableColumn<ReservationHebergement, Integer> colResHeb;
    @FXML
    private TableColumn<ReservationHebergement, String> colResPeriode;
    @FXML
    private TableColumn<ReservationHebergement, Double> colResPrix;
    @FXML
    private TableColumn<ReservationHebergement, String> colResStatut;

    private final ServiceHebergement serviceHebergement = new ServiceHebergement();
    private final ServiceReservationHebergement serviceReservation = new ServiceReservationHebergement();
    private ReservationHebergement reservationSelectionnee;
    private final ObservableList<Hebergement> hebergements = FXCollections.observableArrayList();
    private final ObservableList<ReservationHebergement> reservations = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initCombos();
        initSpinners();
        initTables();
        initListeners();
        chargerDonnees();
        refreshAll();
        setStatus("Prêt.", false);
    }




    private void initCombos() {
        cbType.setItems(FXCollections.observableArrayList(
                "Hotel", "Appartement", "Villa", "Maison d'hotes", "Studio", "Auberge"
        ));
        cbType.setValue("Hotel");

        cbTypeFilter.setItems(FXCollections.observableArrayList(
                "Tous", "Hotel", "Appartement", "Villa", "Maison d'hotes", "Studio", "Auberge"
        ));
        cbTypeFilter.setValue("Tous");

        cbSort.setItems(FXCollections.observableArrayList(
                "Nom A-Z",
                "Prix croissant",
                "Prix décroissant",
                "Capacité croissante",
                "Capacité décroissante"
        ));
        cbSort.setValue("Nom A-Z");

        cbReservationStatut.setItems(FXCollections.observableArrayList(
                "Confirmée", "En attente", "Annulée"
        ));
        cbReservationStatut.setValue("Confirmée");
    }

    private void initSpinners() {
        spCapacite.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 2));
        spCapaciteMin.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 1));
        spNbPersonnes.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));

        sliderBudget.setValue(1000);
        lblBudgetValue.setText("1000 DT");
    }

    private void initTables() {
        colId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getIdHebergement()));
        colNom.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getNom()));
        colType.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getType()));
        colPrix.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPrixParNuit()));
        colCapacite.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getCapacite()));
        colDisponibilite.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().isDisponibilite() ? "Disponible" : "Indisponible"));
        tableReservations.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
                    if (selected != null) {
                        remplirFormulaireReservation(selected);
        tableReservations.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
                    }
                });


        tableHebergements.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                remplirFormulaire(selected);
            }
        });
        colId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getIdHebergement()));
        colNom.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getNom()));
        colType.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getType()));
        colPrix.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPrixParNuit()));
        colCapacite.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getCapacite()));
        colDisponibilite.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().isDisponibilite() ? "Disponible" : "Indisponible"
        ));

        tableHebergements.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                remplirFormulaire(selected);
            }
        });

        colResId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getIdResHeberg()));
        colResHeb.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getIdHebergement()));
        colResPeriode.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getDateDebut() + " -> " + data.getValue().getDateFin()
        ));
        colResPrix.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPrixTotal()));
        colResStatut.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getStatut()));

        tableReservations.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        colResId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getIdResHeberg()));
        colResHeb.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getIdHebergement()));
        colResPeriode.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getDateDebut() + " -> " + data.getValue().getDateFin()
        ));
        colResPrix.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPrixTotal()));
        colResStatut.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getStatut()));
    }

    private void initListeners() {
        tfRecherche.textProperty().addListener((obs, oldVal, newVal) -> refreshAll());
        cbTypeFilter.valueProperty().addListener((obs, oldVal, newVal) -> refreshAll());
        chkDisponibleOnly.selectedProperty().addListener((obs, oldVal, newVal) -> refreshAll());
        cbSort.valueProperty().addListener((obs, oldVal, newVal) -> refreshAll());
        spCapaciteMin.valueProperty().addListener((obs, oldVal, newVal) -> refreshAll());

        sliderBudget.valueProperty().addListener((obs, oldVal, newVal) -> {
            lblBudgetValue.setText(String.format("%.0f DT", newVal.doubleValue()));
            refreshAll();
        });

        cbReservationHebergement.valueProperty().addListener((obs, o, n) -> updatePrixEstime());
        dpDateDebut.valueProperty().addListener((obs, o, n) -> updatePrixEstime());
        dpDateFin.valueProperty().addListener((obs, o, n) -> updatePrixEstime());

        cbReservationHebergement.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Hebergement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom() + " - " + item.getPrixParNuit() + " DT");
            }
        });

        cbReservationHebergement.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Hebergement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom());
            }
        });
    }

    private void remplirFormulaireReservation(ReservationHebergement r) {
        reservationSelectionnee = r;

        Hebergement heb = hebergements.stream()
                .filter(h -> h.getIdHebergement() == r.getIdHebergement())
                .findFirst()
                .orElse(null);

        cbReservationHebergement.setValue(heb);
        dpDateDebut.setValue(r.getDateDebut().toLocalDate());
        dpDateFin.setValue(r.getDateFin().toLocalDate());
        spNbPersonnes.getValueFactory().setValue(r.getNbPersonnes());
        cbReservationStatut.setValue(r.getStatut());
        lblPrixEstime.setText(String.format("%.2f DT", r.getPrixTotal()));
    }
    private void chargerDonnees() {
        try {
            hebergements.setAll(serviceHebergement.recuperer());
            reservations.setAll(serviceReservation.recuperer());
        } catch (SQLException e) {
            setStatus("Erreur chargement : " + e.getMessage(), true);
        }
    }

    private void refreshAll() {
        List<Hebergement> filtered = filtrerHebergements();
        tableHebergements.setItems(FXCollections.observableArrayList(filtered));
        cbReservationHebergement.setItems(FXCollections.observableArrayList(filtered));
        tableReservations.setItems(reservations);
        afficherCards(filtered);
        updateStats(filtered);
        updatePrixEstime();
    }

    private List<Hebergement> filtrerHebergements() {
        String keyword = tfRecherche.getText() == null ? "" : tfRecherche.getText().trim().toLowerCase();
        String type = cbTypeFilter.getValue();
        double budget = sliderBudget.getValue();
        int capaciteMin = spCapaciteMin.getValue();
        boolean disponibleOnly = chkDisponibleOnly.isSelected();

        Comparator<Hebergement> comparator = switch (cbSort.getValue()) {
            case "Prix croissant" -> Comparator.comparingDouble(Hebergement::getPrixParNuit);
            case "Prix décroissant" -> Comparator.comparingDouble(Hebergement::getPrixParNuit).reversed();
            case "Capacité croissante" -> Comparator.comparingInt(Hebergement::getCapacite);
            case "Capacité décroissante" -> Comparator.comparingInt(Hebergement::getCapacite).reversed();
            default -> Comparator.comparing(Hebergement::getNom, String.CASE_INSENSITIVE_ORDER);
        };

        return hebergements.stream()
                .filter(h -> keyword.isEmpty()
                        || safe(h.getNom()).toLowerCase().contains(keyword)
                        || safe(h.getAdresse()).toLowerCase().contains(keyword)
                        || safe(h.getDescription()).toLowerCase().contains(keyword)
                        || safe(h.getServices()).toLowerCase().contains(keyword))
                .filter(h -> "Tous".equals(type) || h.getType().equalsIgnoreCase(type))
                .filter(h -> h.getPrixParNuit() <= budget)
                .filter(h -> h.getCapacite() >= capaciteMin)
                .filter(h -> !disponibleOnly || h.isDisponibilite())
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    private String safe(String text) {
        return text == null ? "" : text;
    }

    private void afficherCards(List<Hebergement> list) {
        flowCards.getChildren().clear();

        for (Hebergement h : list) {
            VBox card = new VBox(10);
            card.getStyleClass().add("premium-card");
            card.setPrefWidth(280);
            card.setAlignment(Pos.TOP_LEFT);

            ImageView img = new ImageView();
            img.setFitWidth(255);
            img.setFitHeight(145);
            img.setPreserveRatio(false);

            String path = h.getImagePath();
            if (path != null && !path.isBlank()) {
                try {
                    File file = new File(path);
                    if (file.exists()) {
                        img.setImage(new Image(file.toURI().toString()));
                    }
                } catch (Exception ignored) {
                }
            }

            Label titre = new Label(h.getNom());
            titre.getStyleClass().add("card-title");

            Label infos = new Label(
                    h.getType() + " | " + h.getAdresse() + "\nPrix: " + h.getPrixParNuit() + " DT | Capacité: " + h.getCapacite()
            );
            infos.getStyleClass().add("card-details");

            Label dispo = new Label(h.isDisponibilite() ? "Disponible" : "Indisponible");
            dispo.getStyleClass().add(h.isDisponibilite() ? "badge-success" : "badge-danger");

            card.getChildren().addAll(img, titre, infos, dispo);

            card.setOnMouseClicked(e -> {
                tableHebergements.getSelectionModel().select(h);
                remplirFormulaire(h);
            });

            flowCards.getChildren().add(card);
        }
    }

    private void updateStats(List<Hebergement> list) {
        long dispo = list.stream().filter(Hebergement::isDisponibilite).count();
        double moyenne = list.stream().mapToDouble(Hebergement::getPrixParNuit).average().orElse(0);

        lblStatsTotal.setText(String.valueOf(list.size()));
        lblStatsDisponibles.setText(String.valueOf(dispo));
        lblStatsMoyenne.setText(String.format("%.2f DT", moyenne));
    }

    private void remplirFormulaire(Hebergement h) {
        tfId.setText(String.valueOf(h.getIdHebergement()));
        tfNom.setText(h.getNom());
        cbType.setValue(h.getType());
        tfAdresse.setText(h.getAdresse());
        tfPrix.setText(String.valueOf(h.getPrixParNuit()));
        spCapacite.getValueFactory().setValue(h.getCapacite());
        chkDisponible.setSelected(h.isDisponibilite());
        taDescription.setText(h.getDescription());
        taServices.setText(h.getServices());
        tfImagePath.setText(h.getImagePath() == null ? "" : h.getImagePath());

        if (h.getImagePath() != null && !h.getImagePath().isBlank()) {
            try {
                File file = new File(h.getImagePath());
                if (file.exists()) {
                    imagePreview.setImage(new Image(file.toURI().toString()));
                } else {
                    imagePreview.setImage(null);
                }
            } catch (Exception e) {
                imagePreview.setImage(null);
            }
        } else {
            imagePreview.setImage(null);
        }
    }

    @FXML
    public void ajouterHebergement() {
        try {
            Hebergement h = lireFormulaire(false);
            serviceHebergement.ajouter(h);
            chargerDonnees();
            refreshAll();
            viderFormulaire();
            setStatus("Hébergement ajouté avec succès", false);
        } catch (Exception e) {
            setStatus("Erreur ajout : " + e.getMessage(), true);
        }
    }

    @FXML
    public void modifierHebergement() {
        try {
            Hebergement h = lireFormulaire(true);
            serviceHebergement.modifier(h);
            chargerDonnees();
            refreshAll();
            setStatus("Hébergement modifié avec succès", false);
        } catch (Exception e) {
            setStatus("Erreur modification : " + e.getMessage(), true);
        }
    }

    @FXML
    public void supprimerHebergement() {
        try {
            if (tfId.getText().isEmpty()) {
                throw new RuntimeException("Sélectionne un hébergement");
            }
            serviceHebergement.supprimer(Integer.parseInt(tfId.getText()));
            chargerDonnees();
            refreshAll();
            viderFormulaire();
            setStatus("Hébergement supprimé avec succès", false);
        } catch (Exception e) {
            setStatus("Erreur suppression : " + e.getMessage(), true);
        }
    }
    @FXML
    public void modifierReservation() {
        try {
            if (reservationSelectionnee == null) {
                throw new RuntimeException("Sélectionne une réservation à modifier");
            }

            Hebergement h = cbReservationHebergement.getValue();

            if (h == null) {
                throw new RuntimeException("Choisir un hébergement");
            }

            if (dpDateDebut.getValue() == null || dpDateFin.getValue() == null) {
                throw new RuntimeException("Choisir les dates");
            }

            if (!dpDateFin.getValue().isAfter(dpDateDebut.getValue())) {
                throw new RuntimeException("La date fin doit être après la date début");
            }

            ReservationHebergement r = new ReservationHebergement();
            r.setIdResHeberg(reservationSelectionnee.getIdResHeberg());
            r.setDateDebut(Date.valueOf(dpDateDebut.getValue()));
            r.setDateFin(Date.valueOf(dpDateFin.getValue()));
            r.setNbPersonnes(spNbPersonnes.getValue());
            r.setIdHebergement(h.getIdHebergement());
            r.setStatut(cbReservationStatut.getValue());
            r.setPrixTotal(calculerPrixTotal(h.getPrixParNuit(), dpDateDebut.getValue(), dpDateFin.getValue()));
            r.setIdUser(1);

            serviceReservation.modifier(r);
            chargerDonnees();
            refreshAll();
            viderFormulaireReservation();
            setStatus("Réservation modifiée avec succès", false);

        } catch (Exception e) {
            setStatus("Erreur modification réservation : " + e.getMessage(), true);
        }
    }
    @FXML
    public void supprimerReservation() {
        try {
            if (reservationSelectionnee == null) {
                throw new RuntimeException("Sélectionne une réservation à supprimer");
            }

            serviceReservation.supprimer(reservationSelectionnee.getIdResHeberg());
            chargerDonnees();
            refreshAll();
            viderFormulaireReservation();
            setStatus("Réservation supprimée avec succès", false);

        } catch (Exception e) {
            setStatus("Erreur suppression réservation : " + e.getMessage(), true);
        }
    }
    @FXML
    public void viderFormulaireReservation() {
        reservationSelectionnee = null;
        cbReservationHebergement.setValue(null);
        dpDateDebut.setValue(null);
        dpDateFin.setValue(null);
        spNbPersonnes.getValueFactory().setValue(1);
        cbReservationStatut.setValue("Confirmée");
        lblPrixEstime.setText("--");
        tableReservations.getSelectionModel().clearSelection();
    }

    @FXML
    public void viderFormulaire() {
        tfId.clear();
        tfNom.clear();
        cbType.setValue("Hotel");
        tfAdresse.clear();
        tfPrix.clear();
        spCapacite.getValueFactory().setValue(2);
        chkDisponible.setSelected(true);
        taDescription.clear();
        taServices.clear();
        tfImagePath.clear();
        imagePreview.setImage(null);
    }

    private Hebergement lireFormulaire(boolean withId) {
        if (tfNom.getText().isEmpty()) {
            throw new RuntimeException("Le nom est obligatoire");
        }
        if (tfAdresse.getText().isEmpty()) {
            throw new RuntimeException("L'adresse est obligatoire");
        }
        if (tfPrix.getText().isEmpty()) {
            throw new RuntimeException("Le prix est obligatoire");
        }

        Hebergement h = new Hebergement();

        if (withId) {
            h.setIdHebergement(Integer.parseInt(tfId.getText()));
        }

        h.setNom(tfNom.getText());
        h.setType(cbType.getValue());
        h.setAdresse(tfAdresse.getText());
        h.setPrixParNuit(Double.parseDouble(tfPrix.getText()));
        h.setCapacite(spCapacite.getValue());
        h.setDisponibilite(chkDisponible.isSelected());
        h.setDescription(taDescription.getText());
        h.setServices(taServices.getText());
        h.setImagePath(tfImagePath.getText());
        h.setImagePath(tfImagePath.getText());
        return h;
    }

    @FXML
    public void choisirImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir une image");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );

        File file = chooser.showOpenDialog(null);
        if (file != null) {
            tfImagePath.setText(file.getAbsolutePath());
            imagePreview.setImage(new Image(file.toURI().toString()));
        }
    }

    @FXML
    public void reinitialiserFiltres() {
        tfRecherche.clear();
        cbTypeFilter.setValue("Tous");
        sliderBudget.setValue(1000);
        spCapaciteMin.getValueFactory().setValue(1);
        chkDisponibleOnly.setSelected(false);
        cbSort.setValue("Nom A-Z");
        refreshAll();
    }

    @FXML
    public void ajouterReservation() {
        try {
            Hebergement h = cbReservationHebergement.getValue();

            if (h == null) {
                throw new RuntimeException("Choisir un hébergement");
            }

            if (dpDateDebut.getValue() == null || dpDateFin.getValue() == null) {
                throw new RuntimeException("Choisir les dates");
            }

            if (!dpDateFin.getValue().isAfter(dpDateDebut.getValue())) {
                throw new RuntimeException("La date fin doit être après la date début");
            }

            ReservationHebergement r = new ReservationHebergement();
            r.setDateDebut(Date.valueOf(dpDateDebut.getValue()));
            r.setDateFin(Date.valueOf(dpDateFin.getValue()));
            r.setNbPersonnes(spNbPersonnes.getValue());
            r.setIdHebergement(h.getIdHebergement());
            r.setStatut(cbReservationStatut.getValue());
            r.setPrixTotal(calculerPrixTotal(h.getPrixParNuit(), dpDateDebut.getValue(), dpDateFin.getValue()));
            r.setIdUser(1);

            serviceReservation.ajouter(r);
            chargerDonnees();
            refreshAll();
            viderFormulaireReservation();
            setStatus("Réservation ajoutée avec succès", false);
        } catch (Exception e) {
            setStatus("Erreur réservation : " + e.getMessage(), true);
        }
    }

    private double calculerPrixTotal(double prixParNuit, LocalDate debut, LocalDate fin) {
        long nuits = Math.max(1, ChronoUnit.DAYS.between(debut, fin));
        return prixParNuit * nuits;
    }

    private void updatePrixEstime() {
        Hebergement h = cbReservationHebergement.getValue();
        if (h == null || dpDateDebut.getValue() == null || dpDateFin.getValue() == null) {
            lblPrixEstime.setText("--");
            return;
        }

        if (!dpDateFin.getValue().isAfter(dpDateDebut.getValue())) {
            lblPrixEstime.setText("--");
            return;
        }

        double total = calculerPrixTotal(h.getPrixParNuit(), dpDateDebut.getValue(), dpDateFin.getValue());
        lblPrixEstime.setText(String.format("%.2f DT", total));
    }

    private void setStatus(String message, boolean error) {
        lblStatus.setText(message);
        lblStatus.setStyle(error
                ? "-fx-text-fill: #c0392b; -fx-font-weight: bold;"
                : "-fx-text-fill: #1e8449; -fx-font-weight: bold;");
    }
}