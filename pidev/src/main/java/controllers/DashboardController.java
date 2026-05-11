package controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import entities.StatData;
import services.ServiceUtilisateur;

// Imports iText 7
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DashboardController {

    private static DashboardController instance;

    public static DashboardController getInstance() {
        return instance;
    }

    // --- TITRES ---
    @FXML private Label lblMainTitle;
    @FXML private Label lblSubTitle;

    // --- KPI CARDS ---
    @FXML private StatCardController cardTotalController;
    @FXML private StatCardController cardActifsController;
    @FXML private StatCardController cardInactifsController;
    @FXML private StatCardController cardAdminsController;

    // --- CHARTS ---
    @FXML private AreaChart<String, Number> inscriptionAreaChart;
    @FXML private BarChart<String, Number> barChartDaily;
    @FXML private PieChart rolePieChart;

    // --- OTHER UI ---
    @FXML private Label lblTotalDonut;
    @FXML private VBox vboxRecentActivity;
    @FXML private DatePicker datePickerFilter;
    @FXML private Button btnTheme;
    @FXML private Label lblNotificationBadge;

    @FXML private VBox mainContainer;
    @FXML private Circle centerCircle;

    @FXML private VBox chartAreaContainer;
    @FXML private VBox chartBarContainer;
    @FXML private VBox chartPieContainer;
    @FXML private VBox activityContainer;
    @FXML private Label lblTotalText;

    private ServiceUtilisateur service = new ServiceUtilisateur();
    private boolean isDarkMode = false;

    @FXML
    public void initialize() {
        instance = this;

        if (datePickerFilter != null) {
            datePickerFilter.setValue(LocalDate.now());
            datePickerFilter.valueProperty().addListener((ov, oldVal, newVal) -> {
                if (newVal != null) {
                    updateChartsWithFilter(newVal);
                }
            });
        }

        System.out.println("Initialisation du Dashboard TripArt...");
        Platform.runLater(this::refreshDashboardData);
    }

    public void refreshDashboardData() {
        Platform.runLater(() -> {
            try {
                int total = service.getCount("");
                int actifs = service.getCount("WHERE statut = 'Actif'");
                int inactifs = service.getCount("WHERE statut = 'Inactif'");
                int admins = service.getCount("WHERE role = 'Admin'");

                int previous = Math.max(0, total - 1);

                if (cardTotalController != null)
                    cardTotalController.chargerDonnees("Utilisateurs", "👥", new StatData(total, previous), "#3b82f6");
                if (cardActifsController != null)
                    cardActifsController.chargerDonnees("Actifs", "●", new StatData(actifs, actifs), "#22c55e");
                if (cardInactifsController != null)
                    cardInactifsController.chargerDonnees("Inactifs", "○", new StatData(inactifs, inactifs), "#ef4444");
                if (cardAdminsController != null)
                    cardAdminsController.chargerDonnees("Admins", "★", new StatData(admins, admins), "#f59e0b");

                updateAreaChart();
                updateChartsWithFilter(datePickerFilter.getValue());
                updateDonutChart(total, admins);
                updateRecentActivity();
                checkNotifications();

                applyThemeColors();

            } catch (Exception e) {
                System.err.println("Erreur refreshDashboardData: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleToggleTheme(ActionEvent event) {
        isDarkMode = !isDarkMode;
        if (mainContainer != null) {
            if (isDarkMode) {
                mainContainer.getStyleClass().add("dark-theme");
            } else {
                mainContainer.getStyleClass().remove("dark-theme");
            }
        }
        applyThemeColors();
    }

    private void applyThemeColors() {
        // Couleurs de base
        String bgColor = isDarkMode ? "#0f172a" : "#f8fafc";
        String cardColor = isDarkMode ? "#1e293b" : "#ffffff";
        String textColor = isDarkMode ? "#f8fafc" : "#1e293b";
        String subTextColor = isDarkMode ? "#94a3b8" : "#64748b";
        String borderColor = isDarkMode ? "#334155" : "#e2e8f0";

        // Application au conteneur principal
        if (mainContainer != null) mainContainer.setStyle("-fx-background-color: " + bgColor + ";");
        if (btnTheme != null) btnTheme.setText(isDarkMode ? "☀️" : "🌙");

        // Titres principaux
        if (lblMainTitle != null) lblMainTitle.setStyle("-fx-text-fill: " + textColor + "; -fx-font-weight: 900;");
        if (lblSubTitle != null) lblSubTitle.setStyle("-fx-text-fill: " + subTextColor + ";");

        // Application aux conteneurs de cartes et graphiques
        String boxStyle = "-fx-background-color: " + cardColor + "; -fx-background-radius: 20; -fx-border-color: " + borderColor + "; -fx-border-width: 1;";
        VBox[] containers = {chartAreaContainer, chartBarContainer, chartPieContainer, activityContainer};

        for (VBox box : containers) {
            if (box != null) {
                box.setStyle(boxStyle);
                for (Node n : box.getChildren()) {
                    if (n instanceof Label) {
                        ((Label) n).setStyle("-fx-text-fill: " + textColor + "; -fx-font-size: 13px; -fx-font-weight: bold;");
                    }
                }
            }
        }

        // Coloration des graphiques
        styleChart(inscriptionAreaChart, textColor, cardColor);
        styleChart(barChartDaily, textColor, cardColor);

        // Donut Chart spécifique
        if (centerCircle != null) centerCircle.setFill(Color.web(cardColor));
        if (lblTotalDonut != null) lblTotalDonut.setTextFill(Color.web(textColor));
        if (lblTotalText != null) lblTotalText.setTextFill(Color.web(subTextColor));

        // Rafraîchir la liste d'activités pour appliquer les nouvelles couleurs
        updateRecentActivity();
    }

    private void styleChart(XYChart<?, ?> chart, String textColor, String plotBg) {
        if (chart == null) return;
        chart.getXAxis().setTickLabelFill(Color.web(textColor));
        chart.getYAxis().setTickLabelFill(Color.web(textColor));

        // Plot background (fond du graphique)
        Node background = chart.lookup(".chart-plot-background");
        if (background != null) background.setStyle("-fx-background-color: " + plotBg + ";");

        // Légendes
        for (Node n : chart.lookupAll(".chart-legend-item")) {
            if (n instanceof Label) ((Label) n).setTextFill(Color.web(textColor));
        }
    }

    private void updateDonutChart(int total, int admins) {
        if (rolePieChart == null) return;
        rolePieChart.getData().clear();
        rolePieChart.getData().add(new PieChart.Data("Utilisateurs", total - admins));
        rolePieChart.getData().add(new PieChart.Data("Admins", admins));
        if (lblTotalDonut != null) lblTotalDonut.setText(String.valueOf(total));
    }

    private void updateChartsWithFilter(LocalDate date) {
        if (barChartDaily == null || date == null) return;
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Inscriptions");
        Map<String, Integer> data = service.getInscriptionsParJourFiltre(date);

        if (data != null && !data.isEmpty()) {
            data.forEach((jour, nb) -> series.getData().add(new XYChart.Data<>(jour, nb)));
        } else {
            series.getData().add(new XYChart.Data<>(date.toString(), 0));
        }
        barChartDaily.getData().clear();
        barChartDaily.getData().add(series);
    }

    private void updateAreaChart() {
        if (inscriptionAreaChart == null) return;
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Inscriptions Mensuelles");
        Map<String, Integer> stats = service.getInscriptionsParMois();
        if (stats != null && !stats.isEmpty()) {
            stats.forEach((mois, nb) -> series.getData().add(new XYChart.Data<>(mois, nb)));
        }
        inscriptionAreaChart.getData().clear();
        inscriptionAreaChart.getData().add(series);
    }

    private void checkNotifications() {
        int count = service.getNewEventCount();
        if (lblNotificationBadge != null) {
            lblNotificationBadge.setText(String.valueOf(count));
            lblNotificationBadge.setVisible(count > 0);
        }
    }

    private void updateRecentActivity() {
        if (vboxRecentActivity == null) return;
        vboxRecentActivity.getChildren().clear();
        vboxRecentActivity.setSpacing(10);

        // Couleurs adaptatives
        String itemBg = isDarkMode ? "#1e293b" : "#ffffff";
        String textColor = isDarkMode ? "#f8fafc" : "#334155";
        String borderColor = isDarkMode ? "#334155" : "#e2e8f0";
        String badgeBg = isDarkMode ? "#334155" : "#f1f5f9";
        String badgeText = isDarkMode ? "#94a3b8" : "#475569";

        List<String> logs = service.getDernieresActivites();
        if (logs == null || logs.isEmpty()) {
            Label empty = new Label("Aucune activité récente");
            empty.setStyle("-fx-text-fill: #94a3b8; -fx-font-style: italic;");
            vboxRecentActivity.getChildren().add(empty);
            return;
        }

        for (String log : logs) {
            HBox row = new HBox(15);
            row.setAlignment(Pos.CENTER_LEFT);
            // CORRECTION PADDING: Augmenté à 10 20 pour plus d'espace à gauche
            row.setStyle("-fx-padding: 10 20; -fx-background-color: " + itemBg + "; " +
                    "-fx-background-radius: 10; -fx-border-color: " + borderColor + "; -fx-border-width: 1;");

            Label icon = new Label(log.contains("Admin") ? "🛡️" : "👤");
            icon.setStyle("-fx-font-size: 16px;");

            // CORRECTION BADGE: Couleurs adaptées au thème
            Label badge = new Label("NEW");
            badge.setStyle("-fx-background-color: " + badgeBg + "; -fx-text-fill: " + badgeText + "; " +
                    "-fx-font-size: 9px; -fx-padding: 2 6; -fx-background-radius: 4; -fx-font-weight: bold;");

            Label text = new Label(log);
            text.setStyle("-fx-text-fill: " + textColor + "; -fx-font-weight: 500;");

            row.getChildren().addAll(icon, badge, text);
            vboxRecentActivity.getChildren().add(row);
        }
    }

    @FXML
    private void handleExportPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter le rapport TripArt");
        fileChooser.setInitialFileName("Rapport_Utilisateurs_" + LocalDate.now() + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));

        File file = fileChooser.showSaveDialog(btnTheme.getScene().getWindow());

        if (file != null) {
            try (PdfWriter writer = new PdfWriter(file.getAbsolutePath());
                 PdfDocument pdf = new PdfDocument(writer);
                 Document document = new Document(pdf)) {

                document.add(new Paragraph("Rapport d'Administration TripArt").setFontSize(22).setBold());
                document.add(new Paragraph("Généré le : " + LocalDate.now() + "\n\n"));

                Table table = new Table(UnitValue.createPercentArray(new float[]{1, 3, 3, 2, 2})).useAllAvailableWidth();
                table.addHeaderCell("ID");
                table.addHeaderCell("Nom");
                table.addHeaderCell("Prénom");
                table.addHeaderCell("Rôle");
                table.addHeaderCell("Statut");

                service.afficherTout().forEach(u -> {
                    table.addCell(String.valueOf(u.getId()));
                    table.addCell(u.getNom());
                    table.addCell(u.getPrenom());
                    table.addCell(u.getRole());
                    table.addCell(u.getStatut());
                });

                document.add(table);

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Export Réussi");
                alert.setContentText("Le rapport PDF a été généré avec succès !");
                alert.showAndWait();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Erreur lors de l'export : " + e.getMessage()).show();
            }
        }
    }
}