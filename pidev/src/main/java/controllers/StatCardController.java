package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import entities.StatData;

public class StatCardController {
    @FXML private Label lblIcon, lblTitle, lblValue, lblTrend;
    @FXML private StackPane iconContainer;
    @FXML private VBox cardRoot;

    /**
     * Remplit la carte avec des données et applique le style coloré.
     * @param titre Nom de la statistique (ex: "Utilisateurs")
     * @param icone Caractère ou icône emoji (ex: "👥")
     * @param data Objet contenant la valeur actuelle et la valeur précédente
     * @param codeCouleur Code HEX pour le thème (ex: "#3b82f6")
     */
    public void chargerDonnees(String titre, String icone, StatData data, String codeCouleur) {
        lblTitle.setText(titre.toUpperCase());
        lblIcon.setText(icone);
        lblValue.setText(String.valueOf(data.getActuel()));

        double actuel = data.getActuel();
        double ancien = data.getPrecedent();
        String tendanceTexte;
        String couleurTendance;

        if (ancien == 0) {
            tendanceTexte = actuel > 0 ? "+100%" : "0%";
            couleurTendance = "#22c55e";
        } else {
            double pourcentage = ((actuel - ancien) / ancien) * 100;
            tendanceTexte = String.format("%s%.1f%%", (pourcentage >= 0 ? "+" : ""), pourcentage);
            couleurTendance = pourcentage >= 0 ? "#22c55e" : "#ef4444";
        }

        lblTrend.setText(tendanceTexte + " vs mois dernier");
        lblTrend.setStyle("-fx-text-fill: " + couleurTendance + ";");

        // Style visuel poli
        iconContainer.setStyle("-fx-background-color: " + codeCouleur + "22; -fx-background-radius: 14;");
        lblIcon.setStyle("-fx-text-fill: " + codeCouleur + ";");
    }
}