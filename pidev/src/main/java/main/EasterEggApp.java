import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;

import java.util.*;

/**
 * ╔══════════════════════════════════════════════════════╗
 * ║   Dashboard JavaFX — avec Easter Egg caché 🥚       ║
 * ║                                                      ║
 * ║  COMMENT DÉCLENCHER L'EASTER EGG :                   ║
 * ║  → Code Konami : ↑ ↑ ↓ ↓ ← → ← → B A               ║
 * ║  → OU cliquer sur la ligne "🥚 Projet Secret"        ║
 * ╚══════════════════════════════════════════════════════╝
 *
 * STRUCTURE DU FICHIER :
 *  1. main() + start()         — lancement JavaFX
 *  2. buildDashboard()         — construction du dashboard scrollable
 *  3. buildKPICard()           — cartes de métriques
 *  4. buildTable()             — tableau des projets
 *  5. setupKonamiCode()        — détection du code Konami
 *  6. triggerEasterEgg()       — overlay Easter Egg
 *  7. buildParticleCanvas()    — animation particules
 *  8. launchConfetti()         — pluie de confettis
 */
public class EasterEggApp extends Application {

    // ── Konami sequence ──────────────────────────────────────────────────────
    private static final String[] KONAMI = {
            "UP","UP","DOWN","DOWN","LEFT","RIGHT","LEFT","RIGHT","B","A"
    };
    private int konamiIndex = 0;
    private ProgressBar konamiBar;

    // ── Particle animation ───────────────────────────────────────────────────
    private AnimationTimer particleTimer;
    private final List<double[]> particles = new ArrayList<>();
    private final Random rnd = new Random();
    private static final String[] COLORS = {"#6c63ff","#3dffa0","#ffd166","#ff4d6d"};

    // ── Root stage reference ─────────────────────────────────────────────────
    private Stage primaryStage;
    private StackPane rootStack;

    // ════════════════════════════════════════════════════════════════════════
    //  1. ENTRY POINT
    // ════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Root = StackPane so we can layer the Easter Egg overlay on top
        rootStack = new StackPane();

        // ── Dashboard (bottom layer) ──
        Node dashboard = buildDashboard();
        rootStack.getChildren().add(dashboard);

        // ── Konami progress bar (always visible at bottom) ──
        konamiBar = new ProgressBar(0);
        konamiBar.setMaxWidth(Double.MAX_VALUE);
        konamiBar.setPrefHeight(3);
        konamiBar.setStyle(
                "-fx-accent: #6c63ff;" +
                        "-fx-control-inner-background: #0f0f13;" +
                        "-fx-background-color: transparent;"
        );
        StackPane.setAlignment(konamiBar, Pos.BOTTOM_CENTER);
        rootStack.getChildren().add(konamiBar);

        Scene scene = new Scene(rootStack, 1100, 720);
        scene.setFill(Color.web("#0f0f13"));

        // ── Keyboard listener (Konami) ──
        setupKonamiCode(scene);

        stage.setTitle("ACME CORP — Dashboard Q2 2026");
        stage.setScene(scene);
        stage.show();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  2. DASHBOARD SCROLLABLE
    // ════════════════════════════════════════════════════════════════════════
    private Node buildDashboard() {

        // ── Top bar ──────────────────────────────────────────────────────────
        Label logo = styledLabel("ACME CORP", "#6c63ff", 14, true);
        Label live  = styledLabel("● Live", "#3dffa0", 11, false);
        Label q2    = styledLabel("Q2 2026", "#5a5a72", 11, false);

        // Live clock
        Label clock = styledLabel("--:--:--", "#5a5a72", 11, false);
        clock.setFont(Font.font("Monospaced", 11));
        Timeline clockTL = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            java.time.LocalTime t = java.time.LocalTime.now();
            clock.setText(String.format("%02d:%02d:%02d", t.getHour(), t.getMinute(), t.getSecond()));
        }));
        clockTL.setCycleCount(Animation.INDEFINITE);
        clockTL.play();

        HBox topBar = new HBox(20, logo, new Spacer(), live, q2, clock);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(14, 32, 14, 32));
        topBar.setStyle(
                "-fx-background-color: #16161d;" +
                        "-fx-border-color: #2a2a38;" +
                        "-fx-border-width: 0 0 1 0;"
        );

        // ── Page title ───────────────────────────────────────────────────────
        Label title    = styledLabel("Tableau de bord — Performance Globale", "#c8c8d8", 22, false);
        title.setFont(Font.font("SansSerif", FontWeight.LIGHT, 22));
        Label subtitle = styledLabel("// Mis à jour automatiquement · Données consolidées · v4.2.1", "#5a5a72", 11, false);
        subtitle.setFont(Font.font("Monospaced", 11));
        VBox titleBox  = new VBox(4, title, subtitle);
        titleBox.setPadding(new Insets(28, 32, 0, 32));

        // ── KPI row ──────────────────────────────────────────────────────────
        HBox kpiRow = new HBox(16,
                buildKPICard("Chiffre d'affaires", "4,2M€",  "↑ +12.4% vs Q1", true,  false),
                buildKPICard("Nouveaux clients",   "847",    "↑ +8.1%",         true,  false),
                buildKPICard("Taux de rétention",  "91.3%",  "↓ -0.7%",         false, false),
                buildKPICard("Moral de l'équipe",  "☕ ∞/10","↑ toujours au max",true, true)
        );
        kpiRow.setPadding(new Insets(24, 32, 0, 32));
        for (Node n : kpiRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // ── Charts row ───────────────────────────────────────────────────────
        Node lineChart  = buildFakeLineChart();
        Node donutChart = buildFakeDonutChart();
        HBox.setHgrow(lineChart, Priority.ALWAYS);
        HBox chartsRow = new HBox(16, lineChart, donutChart);
        chartsRow.setPadding(new Insets(20, 32, 0, 32));

        // ── Table ────────────────────────────────────────────────────────────
        Node table = buildTable();
        VBox.setMargin(table, new Insets(20, 32, 0, 32));

        // ── Hint ─────────────────────────────────────────────────────────────
        Label hint = styledLabel(
                "Psst… essaie le Code Konami sur ton clavier : ↑ ↑ ↓ ↓ ← → ← → B A",
                "#3a3a55", 10, false
        );
        hint.setFont(Font.font("Monospaced", 10));
        hint.setPadding(new Insets(30, 0, 30, 0));

        // ── Scrollable content ───────────────────────────────────────────────
        VBox content = new VBox(0, titleBox, kpiRow, chartsRow, table, hint);
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle("-fx-background-color: #0f0f13;");

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle(
                "-fx-background: #0f0f13;" +
                        "-fx-background-color: #0f0f13;" +
                        "-fx-border-color: transparent;"
        );
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // Auto-scroll animation (haut → bas → haut en boucle)
        setupAutoScroll(scroll);

        VBox root = new VBox(topBar, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        root.setStyle("-fx-background-color: #0f0f13;");
        return root;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  AUTO-SCROLL (haut → bas → haut, en boucle douce)
    // ════════════════════════════════════════════════════════════════════════
    private void setupAutoScroll(ScrollPane scroll) {
        // Direction : true = vers le bas, false = vers le haut
        final boolean[] goingDown = {true};
        final double SPEED = 0.0003; // vitesse de scroll par frame

        AnimationTimer scroller = new AnimationTimer() {
            @Override public void handle(long now) {
                double v = scroll.getVvalue();
                if (goingDown[0]) {
                    v += SPEED;
                    if (v >= 1.0) { v = 1.0; goingDown[0] = false; }
                } else {
                    v -= SPEED;
                    if (v <= 0.0) { v = 0.0; goingDown[0] = true; }
                }
                scroll.setVvalue(v);
            }
        };
        scroller.start();

        // Pause le scroll quand l'utilisateur touche la molette
        scroll.setOnScroll(e -> {
            scroller.stop();
            // Reprend après 3 secondes d'inactivité
            PauseTransition pause = new PauseTransition(Duration.seconds(3));
            pause.setOnFinished(ev -> scroller.start());
            pause.play();
        });
    }

    // ════════════════════════════════════════════════════════════════════════
    //  3. KPI CARD
    // ════════════════════════════════════════════════════════════════════════
    private Node buildKPICard(String label, String value, String delta,
                              boolean positive, boolean secret) {
        Label lbl   = styledLabel(label.toUpperCase() + (secret ? " 🔒" : ""),
                "#5a5a72", 10, false);
        lbl.setFont(Font.font("Monospaced", 10));

        Label val   = styledLabel(value, "#c8c8d8", 26, true);
        if (secret) val.setStyle(val.getStyle() + "-fx-opacity:0.2;");

        Label delt  = styledLabel(delta, positive ? "#3dffa0" : "#ff4d6d", 11, false);
        delt.setFont(Font.font("Monospaced", 11));

        VBox card = new VBox(8, lbl, val, delt);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: #16161d;" +
                        "-fx-border-color: #2a2a38;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        );

        // Hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle(
                    "-fx-background-color: #1a1a26;" +
                            "-fx-border-color: #6c63ff;" +
                            "-fx-border-radius: 6;" +
                            "-fx-background-radius: 6;" +
                            "-fx-cursor: hand;"
            );
            if (secret) val.setStyle(""); // révèle la valeur secrète
        });
        card.setOnMouseExited(e -> {
            card.setStyle(
                    "-fx-background-color: #16161d;" +
                            "-fx-border-color: #2a2a38;" +
                            "-fx-border-radius: 6;" +
                            "-fx-background-radius: 6;"
            );
            if (secret) val.setStyle(val.getStyle() + "-fx-opacity:0.2;");
        });
        return card;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  FAKE LINE CHART (Canvas pur JavaFX)
    // ════════════════════════════════════════════════════════════════════════
    private Node buildFakeLineChart() {
        Canvas canvas = new Canvas(600, 180);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        double[] data   = {280, 320, 290, 410, 380, 450, 420};
        String[] labels = {"Oct","Nov","Déc","Jan","Fév","Mar","Avr"};
        double max = 500, min = 200;
        double w = 600, h = 160;
        double padL = 40, padR = 10, padT = 10, padB = 24;
        double cw = w - padL - padR, ch = h - padT - padB;

        // Grid lines
        gc.setStroke(Color.web("#2a2a38")); gc.setLineWidth(0.5);
        for (int i = 0; i <= 4; i++) {
            double y = padT + (i / 4.0) * ch;
            gc.strokeLine(padL, y, w - padR, y);
            gc.setFill(Color.web("#5a5a72"));
            gc.setFont(Font.font("Monospaced", 9));
            gc.fillText(String.valueOf((int)(max - (i / 4.0) * (max - min))), 2, y + 4);
        }

        // Helper lambdas replaced with methods below
        double[] xs = new double[data.length];
        double[] ys = new double[data.length];
        for (int i = 0; i < data.length; i++) {
            xs[i] = padL + (i / (double)(data.length - 1)) * cw;
            ys[i] = padT + ch - ((data[i] - min) / (max - min)) * ch;
        }

        // Area fill
        LinearGradient grad = new LinearGradient(
                0, padT, 0, padT + ch, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#6c63ff", 0.25)),
                new Stop(1, Color.web("#6c63ff", 0.0))
        );
        gc.setFill(grad);
        gc.beginPath();
        gc.moveTo(xs[0], ys[0]);
        for (int i = 1; i < data.length; i++) gc.lineTo(xs[i], ys[i]);
        gc.lineTo(xs[data.length-1], padT + ch);
        gc.lineTo(xs[0], padT + ch);
        gc.closePath();
        gc.fill();

        // Line
        gc.setStroke(Color.web("#6c63ff")); gc.setLineWidth(2);
        gc.beginPath();
        gc.moveTo(xs[0], ys[0]);
        for (int i = 1; i < data.length; i++) gc.lineTo(xs[i], ys[i]);
        gc.stroke();

        // Dots
        for (int i = 0; i < data.length; i++) {
            gc.setFill(Color.web("#6c63ff")); gc.fillOval(xs[i]-4, ys[i]-4, 8, 8);
            gc.setFill(Color.web("#16161d")); gc.fillOval(xs[i]-2.5, ys[i]-2.5, 5, 5);
            gc.setFill(Color.web("#5a5a72"));
            gc.setFont(Font.font("Monospaced", 9));
            gc.fillText(labels[i], xs[i]-8, h);
        }

        Label title = styledLabel("ÉVOLUTION MENSUELLE (k€)", "#5a5a72", 10, false);
        title.setFont(Font.font("Monospaced", 10));
        VBox box = new VBox(8, title, canvas);
        box.setPadding(new Insets(16));
        box.setStyle(
                "-fx-background-color: #16161d;" +
                        "-fx-border-color: #2a2a38;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        );
        return box;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  FAKE DONUT CHART
    // ════════════════════════════════════════════════════════════════════════
    private Node buildFakeDonutChart() {
        Canvas canvas = new Canvas(220, 160);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        double[] data   = {42, 28, 19, 11};
        String[] labels = {"SaaS","Services","Licences","Autres"};
        String[] cols   = {"#6c63ff","#3dffa0","#ffd166","#ff4d6d"};
        double cx = 80, cy = 80, r = 55, inner = 32;
        double start = -Math.PI / 2, total = 100;

        for (int i = 0; i < data.length; i++) {
            double angle = (data[i] / total) * 2 * Math.PI;
            gc.setFill(Color.web(cols[i]));
            gc.fillArc(cx - r, cy - r, r * 2, r * 2,
                    Math.toDegrees(-start), Math.toDegrees(-angle), javafx.scene.shape.ArcType.ROUND);
            start += angle;
        }
        // Inner hole
        gc.setFill(Color.web("#16161d"));
        gc.fillOval(cx - inner, cy - inner, inner * 2, inner * 2);
        // Center text
        gc.setFill(Color.web("#c8c8d8"));
        gc.setFont(Font.font("Monospaced", FontWeight.BOLD, 11));
        gc.fillText("Q2", cx - 9, cy + 4);

        // Legend
        for (int i = 0; i < labels.length; i++) {
            gc.setFill(Color.web(cols[i]));
            gc.fillRoundRect(150, 18 + i * 22, 10, 10, 3, 3);
            gc.setFill(Color.web("#5a5a72"));
            gc.setFont(Font.font("Monospaced", 9));
            gc.fillText(labels[i] + " " + (int)data[i] + "%", 164, 27 + i * 22);
        }

        Label title = styledLabel("RÉPARTITION PAR SEGMENT", "#5a5a72", 10, false);
        title.setFont(Font.font("Monospaced", 10));
        VBox box = new VBox(8, title, canvas);
        box.setPadding(new Insets(16));
        box.setMinWidth(260);
        box.setStyle(
                "-fx-background-color: #16161d;" +
                        "-fx-border-color: #2a2a38;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        );
        return box;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  4. TABLE DES PROJETS
    // ════════════════════════════════════════════════════════════════════════
    private Node buildTable() {
        String[][] rows = {
                {"Refonte plateforme",  "Tech",      "78%",  "En bonne voie", "green"},
                {"Campagne Printemps",  "Marketing", "55%",  "En cours",      "yellow"},
                {"Migration BDD",       "Infra",     "92%",  "Presque fini",  "green"},
                {"Recrutement Q3",      "RH",        "30%",  "Attention",     "red"},
                {"🥚 Projet Secret",    "???",       "100%", "À découvrir",   "yellow"},
        };

        GridPane grid = new GridPane();
        grid.setHgap(0); grid.setVgap(0);
        grid.setStyle("-fx-background-color: #16161d;");

        String[] headers = {"Projet","Équipe","Avancement","Statut"};
        for (int c = 0; c < headers.length; c++) {
            Label h = styledLabel(headers[c].toUpperCase(), "#5a5a72", 10, false);
            h.setFont(Font.font("Monospaced", 10));
            h.setPadding(new Insets(10, 14, 10, 14));
            h.setBorder(new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(
                    Color.web("#2a2a38"), javafx.scene.layout.BorderStrokeStyle.SOLID,
                    CornerRadii.EMPTY, new BorderWidths(0,0,1,0)
            )));
            h.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(h, Priority.ALWAYS);
            grid.add(h, c, 0);
        }

        for (int r = 0; r < rows.length; r++) {
            String[] row = rows[r];
            boolean isSecret = row[0].contains("Secret");
            final int rowIdx = r + 1;

            for (int c = 0; c < 4; c++) {
                Label cell;
                if (c == 3) {
                    // Badge
                    cell = styledLabel(row[3], badgeColor(row[4]), 10, false);
                    cell.setFont(Font.font("Monospaced", 10));
                    cell.setStyle(
                            "-fx-background-color:" + badgeBg(row[4]) + ";" +
                                    "-fx-text-fill:" + badgeColor(row[4]) + ";" +
                                    "-fx-padding: 2 8 2 8;" +
                                    "-fx-background-radius:3;"
                    );
                    HBox wrap = new HBox(cell);
                    wrap.setPadding(new Insets(8, 14, 8, 14));
                    wrap.setAlignment(Pos.CENTER_LEFT);
                    wrap.setMaxWidth(Double.MAX_VALUE);
                    if (r < rows.length - 1)
                        addBottomBorder(wrap);
                    styleRow(wrap, isSecret, null);
                    grid.add(wrap, c, rowIdx);
                } else {
                    cell = styledLabel(row[c], "#c8c8d8", 13, false);
                    cell.setPadding(new Insets(10, 14, 10, 14));
                    cell.setMaxWidth(Double.MAX_VALUE);
                    GridPane.setHgrow(cell, Priority.ALWAYS);
                    if (r < rows.length - 1) addBottomBorder(cell);
                    styleRow(cell, isSecret, null);
                    grid.add(cell, c, rowIdx);
                }
            }

            // Click on "Projet Secret" row → Easter Egg
            if (isSecret) {
                for (int c = 0; c < 4; c++) {
                    Node n = getNodeFromGrid(grid, c, rowIdx);
                    if (n != null) {
                        n.setStyle(n.getStyle() + "-fx-cursor:hand;");
                        n.setOnMouseClicked(e -> triggerEasterEgg());
                    }
                }
            }
        }

        Label title = styledLabel("PROJETS EN COURS", "#5a5a72", 10, false);
        title.setFont(Font.font("Monospaced", 10));
        title.setPadding(new Insets(0, 0, 10, 0));

        VBox box = new VBox(title, grid);
        box.setPadding(new Insets(20));
        box.setStyle(
                "-fx-background-color: #16161d;" +
                        "-fx-border-color: #2a2a38;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        );
        return box;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  5. KONAMI CODE LISTENER
    // ════════════════════════════════════════════════════════════════════════
    private void setupKonamiCode(Scene scene) {
        scene.setOnKeyPressed(e -> {
            String key = switch (e.getCode()) {
                case UP    -> "UP";
                case DOWN  -> "DOWN";
                case LEFT  -> "LEFT";
                case RIGHT -> "RIGHT";
                case B     -> "B";
                case A     -> "A";
                default    -> "";
            };

            if (key.equals(KONAMI[konamiIndex])) {
                konamiIndex++;
                konamiBar.setProgress((double) konamiIndex / KONAMI.length);

                if (konamiIndex == KONAMI.length) {
                    konamiIndex = 0;
                    konamiBar.setProgress(0);
                    triggerEasterEgg();
                }
            } else {
                konamiIndex = 0;
                konamiBar.setProgress(0);
            }
        });
    }

    // ════════════════════════════════════════════════════════════════════════
    //  6. EASTER EGG OVERLAY
    // ════════════════════════════════════════════════════════════════════════
    private void triggerEasterEgg() {
        // ── Particle canvas (background) ──
        Canvas particleCanvas = buildParticleCanvas();

        // ── Emoji ──
        Label emoji = new Label("🥚");
        emoji.setStyle("-fx-font-size: 64px;");
        ScaleTransition bounce = new ScaleTransition(Duration.millis(600), emoji);
        bounce.setFromX(1); bounce.setToX(1.15);
        bounce.setFromY(1); bounce.setToY(0.85);
        bounce.setAutoReverse(true);
        bounce.setCycleCount(Animation.INDEFINITE);
        bounce.play();

        // ── Title ──
        Label eggTitle = new Label("Félicitations, curieux·se !");
        eggTitle.setStyle(
                "-fx-font-family: Monospaced;" +
                        "-fx-font-size: 36px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );
        // Gradient shimmer via glow effect
        Glow glow = new Glow(0.4);
        eggTitle.setEffect(glow);

        // ── Message ──
        Label msg = new Label(
                "Tu viens de trouver l'Easter Egg caché dans notre dashboard.\n" +
                        "Preuve que tu es du genre à lire la doc jusqu'au bout.\n" +
                        "C'est exactement ce genre de détails qui fait une super équipe. 🚀"
        );
        msg.setStyle("-fx-font-size: 14px; -fx-text-fill: #8888aa; -fx-text-alignment: center;");
        msg.setWrapText(true);
        msg.setTextAlignment(TextAlignment.CENTER);

        // ── Quote ──
        VBox quoteBox = new VBox(4);
        quoteBox.setStyle(
                "-fx-border-color: #6c63ff;" +
                        "-fx-border-width: 0 0 0 3;" +
                        "-fx-padding: 0 0 0 14;"
        );
        Label quote  = styledLabel(
                "« Le code, c'est comme l'humour :\nsi tu dois l'expliquer, c'est raté. »",
                "#5a5a72", 12, false);
        quote.setFont(Font.font("Monospaced", 12));
        quote.setWrapText(true);
        Label author = styledLabel(
                "— Un dev sage (probablement en train de boire un café)",
                "#6c63ff", 11, false);
        author.setFont(Font.font("Monospaced", 11));
        quoteBox.getChildren().addAll(quote, author);

        // ── Close button ──
        Button closeBtn = new Button("[ ESC ] Retour au travail 😅");
        closeBtn.setStyle(
                "-fx-font-family: Monospaced;" +
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: #5a5a72;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: #2a2a38;" +
                        "-fx-border-radius: 4;" +
                        "-fx-padding: 10 24 10 24;" +
                        "-fx-cursor: hand;"
        );
        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle(
                "-fx-font-family: Monospaced;" +
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: #6c63ff;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: #6c63ff;" +
                        "-fx-border-radius: 4;" +
                        "-fx-padding: 10 24 10 24;" +
                        "-fx-cursor: hand;"
        ));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle(
                "-fx-font-family: Monospaced;" +
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: #5a5a72;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: #2a2a38;" +
                        "-fx-border-radius: 4;" +
                        "-fx-padding: 10 24 10 24;" +
                        "-fx-cursor: hand;"
        ));

        // ── Content VBox ──
        VBox content = new VBox(20, emoji, eggTitle, msg, quoteBox, closeBtn);
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(600);
        content.setPadding(new Insets(40));

        // ── Overlay ──
        StackPane overlay = new StackPane(particleCanvas, content);
        overlay.setStyle("-fx-background-color: rgba(10,10,15,0.97);");
        overlay.setAlignment(Pos.CENTER);

        // Slide-in animation
        overlay.setOpacity(0);
        rootStack.getChildren().add(overlay);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(400), overlay);
        fadeIn.setToValue(1); fadeIn.play();

        // Close actions
        Runnable close = () -> {
            if (particleTimer != null) particleTimer.stop();
            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), overlay);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(e -> rootStack.getChildren().remove(overlay));
            fadeOut.play();
        };
        closeBtn.setOnAction(e -> close.run());
        overlay.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) close.run();
        });
        overlay.setFocusTraversable(true);
        overlay.requestFocus();

        // ── Confetti ──
        launchConfetti(overlay);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  7. PARTICLE CANVAS
    // ════════════════════════════════════════════════════════════════════════
    private Canvas buildParticleCanvas() {
        Canvas canvas = new Canvas(1100, 720);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        particles.clear();
        for (int i = 0; i < 80; i++) {
            particles.add(new double[]{
                    rnd.nextDouble() * 1100,           // x
                    rnd.nextDouble() * 720,            // y
                    (rnd.nextDouble() - 0.5) * 0.6,   // vx
                    (rnd.nextDouble() - 0.5) * 0.6,   // vy
                    rnd.nextDouble() * 2 + 0.5,        // radius
                    rnd.nextInt(COLORS.length)          // color index
            });
        }

        particleTimer = new AnimationTimer() {
            @Override public void handle(long now) {
                gc.clearRect(0, 0, 1100, 720);
                for (double[] p : particles) {
                    p[0] += p[2]; p[1] += p[3];
                    if (p[0] < 0) p[0] = 1100;
                    if (p[0] > 1100) p[0] = 0;
                    if (p[1] < 0) p[1] = 720;
                    if (p[1] > 720) p[1] = 0;
                    String col = COLORS[(int)p[5]];
                    gc.setFill(Color.web(col, 0.5));
                    gc.fillOval(p[0] - p[4], p[1] - p[4], p[4]*2, p[4]*2);
                }
                // Connections
                for (int i = 0; i < particles.size(); i++) {
                    double[] a = particles.get(i);
                    for (int j = i + 1; j < particles.size(); j++) {
                        double[] b = particles.get(j);
                        double d = Math.hypot(a[0]-b[0], a[1]-b[1]);
                        if (d < 120) {
                            gc.setStroke(Color.web(COLORS[(int)a[5]], (1-d/120)*0.12));
                            gc.setLineWidth(0.5);
                            gc.strokeLine(a[0], a[1], b[0], b[1]);
                        }
                    }
                }
            }
        };
        particleTimer.start();
        return canvas;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  8. CONFETTI
    // ════════════════════════════════════════════════════════════════════════
    private void launchConfetti(StackPane overlay) {
        String[] cols = {"#6c63ff","#3dffa0","#ffd166","#ff4d6d","#ffffff"};
        for (int i = 0; i < 60; i++) {
            final int fi = i;
            PauseTransition delay = new PauseTransition(Duration.millis(fi * 30));
            delay.setOnFinished(e -> {
                Rectangle piece = new Rectangle(8, 8);
                piece.setFill(Color.web(cols[rnd.nextInt(cols.length)]));
                piece.setArcWidth(rnd.nextBoolean() ? 8 : 0);
                piece.setArcHeight(rnd.nextBoolean() ? 8 : 0);
                piece.setTranslateX(rnd.nextDouble() * 1100 - 550);
                piece.setTranslateY(-380);
                overlay.getChildren().add(piece);

                TranslateTransition fall = new TranslateTransition(
                        Duration.millis(1500 + rnd.nextInt(1000)), piece);
                fall.setByY(900);
                RotateTransition rot = new RotateTransition(
                        Duration.millis(1500 + rnd.nextInt(1000)), piece);
                rot.setByAngle(720);
                FadeTransition fade = new FadeTransition(
                        Duration.millis(1500 + rnd.nextInt(1000)), piece);
                fade.setToValue(0);
                fade.setOnFinished(ev -> overlay.getChildren().remove(piece));

                new ParallelTransition(piece, fall, rot, fade).play();
            });
            delay.play();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ════════════════════════════════════════════════════════════════════════
    private Label styledLabel(String text, String color, int size, boolean bold) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:" + color + "; -fx-font-size:" + size + ";");
        if (bold) l.setFont(Font.font("SansSerif", FontWeight.BOLD, size));
        return l;
    }

    private void addBottomBorder(Region r) {
        r.setBorder(new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(
                Color.web("#2a2a38"), javafx.scene.layout.BorderStrokeStyle.SOLID,
                CornerRadii.EMPTY, new BorderWidths(0,0,1,0)
        )));
    }

    private void styleRow(Node n, boolean highlight, Object unused) {
        if (highlight) n.setStyle(n.getStyle() + "-fx-background-color:#1a1a26;");
    }

    private String badgeColor(String type) {
        return switch (type) {
            case "green"  -> "#3dffa0";
            case "red"    -> "#ff4d6d";
            default       -> "#ffd166";
        };
    }

    private String badgeBg(String type) {
        return switch (type) {
            case "green"  -> "rgba(61,255,160,0.1)";
            case "red"    -> "rgba(255,77,109,0.1)";
            default       -> "rgba(255,209,102,0.1)";
        };
    }

    private Node getNodeFromGrid(GridPane grid, int col, int row) {
        for (Node n : grid.getChildren()) {
            if (GridPane.getColumnIndex(n) == col && GridPane.getRowIndex(n) == row)
                return n;
        }
        return null;
    }

    /** Spacer helper */
    static class Spacer extends Region {
        Spacer() { HBox.setHgrow(this, Priority.ALWAYS); }
    }
}
