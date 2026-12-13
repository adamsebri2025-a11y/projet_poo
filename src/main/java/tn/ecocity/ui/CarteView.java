package tn.ecocity.ui;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import tn.ecocity.model.AgentMunicipal;
import tn.ecocity.model.EquipementUrbain;
import tn.ecocity.model.Localisable;
import tn.ecocity.model.Position;
import tn.ecocity.model.Utilisateur;
import tn.ecocity.service.EcoCityService;
import tn.ecocity.service.Tournee;

/**
 * Écran 6 : carte interactive de la ville en direct.
 * Dessin sur Canvas, simulation temps réel (Timeline), calcul et exécution de tournée optimisée.
 */
public class CarteView implements Vue {
    private static final Color VERT = Color.web("#2e7d32");
    private static final Color ORANGE = Color.web("#ef6c00");
    private static final Color ROUGE = Color.web("#c62828");
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final EcoCityService service = EcoCityService.getInstance();
    private final Utilisateur utilisateur;
    private final BorderPane racine = new BorderPane();
    private final Pane zone = new Pane();
    private final Canvas canvas = new Canvas();

    private final Label detailTitre = new Label("Cliquez sur un équipement");
    private final Label detailType = new Label();
    private final Label detailInfos = new Label();
    private final ProgressBar barreUtilisation = new ProgressBar(0);
    private final Label detailEtat = new Label();
    private final Button boutonMaintenance = new Button("🔧 Effectuer la maintenance");
    private final TextArea resultatTournee = new TextArea();
    private final ObservableList<String> journal = FXCollections.observableArrayList();
    private final ToggleButton boutonSimulation = new ToggleButton("▶ Lancer la simulation");
    private final Label compteur = new Label();

    private final Timeline timeline;
    private EquipementUrbain selection;
    private Tournee tournee;
    private double minLat, maxLat, minLon, maxLon;

    public CarteView(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        timeline = new Timeline(new KeyFrame(Duration.seconds(2.5), e -> pasDeSimulation()));
        timeline.setCycleCount(Animation.INDEFINITE);
        construire();
    }

    // ---------------- Construction de l'écran ----------------
    private void construire() {
        zone.setMinSize(0, 0);
        zone.getChildren().add(canvas);
        canvas.widthProperty().bind(zone.widthProperty());
        canvas.heightProperty().bind(zone.heightProperty());
        canvas.widthProperty().addListener((o, a, b) -> dessiner());
        canvas.heightProperty().addListener((o, a, b) -> dessiner());
        canvas.setOnMouseClicked(this::surClic);

        Label titre = new Label("Carte de la ville en direct");
        titre.getStyleClass().add("titre-page");
        boutonSimulation.setOnAction(e -> basculerSimulation());
        compteur.setStyle("-fx-text-fill: #546e7a;");
        HBox haut = new HBox(16, titre, boutonSimulation, compteur);
        haut.setAlignment(Pos.CENTER_LEFT);
        haut.setPadding(new Insets(14, 20, 10, 20));

        // Panneau de détails
        detailTitre.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1b5e20;");
        detailTitre.setWrapText(true);
        detailInfos.setWrapText(true);
        barreUtilisation.setMaxWidth(Double.MAX_VALUE);
        boutonMaintenance.setMaxWidth(Double.MAX_VALUE);
        boutonMaintenance.setVisible(false);
        boutonMaintenance.setManaged(false);
        boutonMaintenance.setOnAction(e -> maintenirSelection());
        VBox detail = new VBox(6, detailTitre, detailType, detailInfos, new Label("Utilisation"),
                barreUtilisation, detailEtat, boutonMaintenance);
        detail.setPadding(new Insets(12));
        detail.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        VBox panneau = new VBox(10, detail);
        if (utilisateur instanceof AgentMunicipal agent) {
            Button calculer = new Button("🧭 Calculer la tournée optimisée");
            calculer.setMaxWidth(Double.MAX_VALUE);
            calculer.setOnAction(e -> calculerTournee());
            Button executer = new Button("✅ Exécuter la tournée");
            executer.getStyleClass().add("bouton-principal");
            executer.setMaxWidth(Double.MAX_VALUE);
            executer.setOnAction(e -> executerTournee(agent));
            resultatTournee.setEditable(false);
            resultatTournee.setWrapText(true);
            resultatTournee.setPrefRowCount(6);
            resultatTournee.setPromptText("La tournée de maintenance apparaîtra ici.");
            panneau.getChildren().addAll(calculer, executer, resultatTournee);
        }
        Label titreJournal = new Label("Journal d'alertes");
        titreJournal.getStyleClass().add("titre-section");
        ListView<String> listeJournal = new ListView<>(journal);
        listeJournal.setPlaceholder(new Label("Lancez la simulation pour voir les alertes"));
        VBox.setVgrow(listeJournal, Priority.ALWAYS);
        panneau.getChildren().addAll(titreJournal, listeJournal);
        panneau.setPrefWidth(330);
        panneau.setMinWidth(330);
        panneau.setPadding(new Insets(0, 20, 20, 10));

        racine.setTop(haut);
        racine.setCenter(zone);
        racine.setRight(panneau);
        BorderPane.setMargin(zone, new Insets(0, 0, 20, 20));
    }

    // ---------------- Projection géographique ----------------
    private void calculerLimites() {
        minLat = Double.MAX_VALUE; maxLat = -Double.MAX_VALUE;
        minLon = Double.MAX_VALUE; maxLon = -Double.MAX_VALUE;
        for (Localisable p : service.getEquipements()) etendre(p);
        etendre(service.getDepot());
        if (maxLat - minLat < 1e-6) { maxLat += 0.01; minLat -= 0.01; }
        if (maxLon - minLon < 1e-6) { maxLon += 0.01; minLon -= 0.01; }
    }

    private void etendre(Localisable p) {
        minLat = Math.min(minLat, p.getLatitude());
        maxLat = Math.max(maxLat, p.getLatitude());
        minLon = Math.min(minLon, p.getLongitude());
        maxLon = Math.max(maxLon, p.getLongitude());
    }

    private double[] projeter(Localisable p) {
        double marge = 55;
        double x = marge + (p.getLongitude() - minLon) / (maxLon - minLon) * (canvas.getWidth() - 2 * marge - 70);
        double y = marge + (maxLat - p.getLatitude()) / (maxLat - minLat) * (canvas.getHeight() - 2 * marge);
        return new double[] { x, y };
    }

    // ---------------- Dessin ----------------
    private Color couleurEtat(EquipementUrbain e) {
        if (!e.isEnService()) return ROUGE;
        return e.necessiteMaintenance() ? ORANGE : VERT;
    }

    private void dessiner() {
        double w = canvas.getWidth(), h = canvas.getHeight();
        if (w < 10 || h < 10) return;
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#eaf4ea"));
        g.fillRect(0, 0, w, h);
        g.setStroke(Color.web("#d6e8d6"));
        g.setLineWidth(1);
        for (double x = 0; x < w; x += 50) g.strokeLine(x, 0, x, h);
        for (double y = 0; y < h; y += 50) g.strokeLine(0, y, w, y);

        // Quartiers de référence
        g.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        for (Position p : service.getLieuxReference()) {
            double[] xy = projeter(p);
            g.setFill(Color.web("#b7ccb7"));
            g.fillOval(xy[0] - 4, xy[1] - 4, 8, 8);
            g.setFill(Color.web("#7f9c7f"));
            g.fillText(p.getNom(), xy[0] + 8, xy[1] - 8);
        }

        // Tournée
        double[] dep = projeter(service.getDepot());
        if (tournee != null && !tournee.getEtapes().isEmpty()) {
            g.setStroke(Color.web("#1565c0"));
            g.setLineWidth(3);
            g.setLineDashes(10, 7);
            double[] prec = dep;
            for (EquipementUrbain e : tournee.getEtapes()) {
                double[] xy = projeter(e);
                g.strokeLine(prec[0], prec[1], xy[0], xy[1]);
                prec = xy;
            }
            g.strokeLine(prec[0], prec[1], dep[0], dep[1]);
            g.setLineDashes(null);
        }

        // Dépôt
        g.setFill(Color.web("#0d47a1"));
        g.fillRect(dep[0] - 9, dep[1] - 9, 18, 18);
        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        g.fillText("D", dep[0] - 4, dep[1] + 4);
        g.setFill(Color.web("#0d47a1"));
        g.fillText("Dépôt", dep[0] + 12, dep[1] + 4);

        // Équipements
        for (EquipementUrbain e : service.getEquipements()) {
            double[] xy = projeter(e);
            if (e == selection) {
                g.setStroke(Color.web("#1565c0"));
                g.setLineWidth(3);
                g.strokeOval(xy[0] - 18, xy[1] - 18, 36, 36);
            }
            g.setFill(couleurEtat(e));
            g.fillOval(xy[0] - 12, xy[1] - 12, 24, 24);
            g.setStroke(Color.WHITE);
            g.setLineWidth(2);
            g.strokeOval(xy[0] - 12, xy[1] - 12, 24, 24);
            g.setFill(Color.WHITE);
            g.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            g.fillText(e.getType().substring(0, 1), xy[0] - 4, xy[1] + 4);
        }

        // Numéros d'étapes
        if (tournee != null) {
            int n = 1;
            for (EquipementUrbain e : tournee.getEtapes()) {
                double[] xy = projeter(e);
                g.setFill(Color.web("#1565c0"));
                g.fillOval(xy[0] + 8, xy[1] - 22, 17, 17);
                g.setFill(Color.WHITE);
                g.setFont(Font.font("Arial", FontWeight.BOLD, 11));
                g.fillText(String.valueOf(n++), xy[0] + (n > 10 ? 10 : 13), xy[1] - 9);
            }
        }
        dessinerLegende(g, h);
    }

    private void dessinerLegende(GraphicsContext g, double h) {
        double x = canvas.getWidth() - 225, y = h - 92;
        g.setFill(Color.web("#ffffffdd"));
        g.fillRoundRect(x - 6, y - 6, 215, 88, 10, 10);
        g.setFont(Font.font("Arial", 12));
        Color[] couleurs = { VERT, ORANGE, ROUGE };
        String[] textes = { "En bon état", "À maintenir", "Hors service" };
        for (int i = 0; i < 3; i++) {
            g.setFill(couleurs[i]);
            g.fillOval(x, y + i * 20, 13, 13);
            g.setFill(Color.web("#37474f"));
            g.fillText(textes[i], x + 20, y + 11 + i * 20);
        }
        g.setFill(Color.web("#37474f"));
        g.fillText("P poubelle  C conteneur  S vélos  B borne", x, y + 74);
    }

    // ---------------- Interactions ----------------
    private void surClic(MouseEvent ev) {
        EquipementUrbain proche = null;
        double meilleure = 20;
        for (EquipementUrbain e : service.getEquipements()) {
            double[] xy = projeter(e);
            double d = Math.hypot(xy[0] - ev.getX(), xy[1] - ev.getY());
            if (d < meilleure) {
                meilleure = d;
                proche = e;
            }
        }
        selection = proche;
        afficherDetail();
        dessiner();
    }

    private void afficherDetail() {
        EquipementUrbain e = selection;
        if (e == null) {
            detailTitre.setText("Cliquez sur un équipement");
            detailType.setText("");
            detailInfos.setText("");
            detailEtat.setText("");
            barreUtilisation.setProgress(0);
            boutonMaintenance.setVisible(false);
            boutonMaintenance.setManaged(false);
            return;
        }
        detailTitre.setText(e.getNom());
        detailType.setText(e.getId() + " – " + e.getType() + " – " + e.getQuartier());
        detailInfos.setText(e.getDetails());
        barreUtilisation.setProgress(e.getTauxUtilisation() / 100.0);
        String etat = !e.isEnService() ? "🔴 Hors service" : e.necessiteMaintenance() ? "🟠 À maintenir" : "🟢 En bon état";
        detailEtat.setText(etat);
        boolean agent = utilisateur.peutGererEquipements();
        boolean visible = agent && e.necessiteMaintenance();
        boutonMaintenance.setVisible(visible);
        boutonMaintenance.setManaged(visible);
    }

    private void maintenirSelection() {
        if (selection == null || !(utilisateur instanceof AgentMunicipal agent)) return;
        selection.effectuerMaintenance();
        agent.incrementerInterventions();
        ajouterJournal("🔧 Maintenance effectuée : " + selection.getNom());
        afficherDetail();
        dessiner();
    }

    private void basculerSimulation() {
        if (boutonSimulation.isSelected()) {
            boutonSimulation.setText("⏸ Arrêter la simulation");
            timeline.play();
        } else {
            boutonSimulation.setText("▶ Lancer la simulation");
            timeline.pause();
        }
    }

    private void pasDeSimulation() {
        List<String> alertes = service.avancerSimulation();
        for (String a : alertes) ajouterJournal(a);
        compteur.setText("Simulation en cours – " + service.getEquipementsAMaintenir().size() + " équipement(s) à maintenir");
        afficherDetail();
        dessiner();
    }

    private void ajouterJournal(String message) {
        journal.add(0, LocalTime.now().format(HEURE) + "  " + message);
        while (journal.size() > 60) journal.remove(journal.size() - 1);
    }

    private void calculerTournee() {
        tournee = service.planifierTournee();
        if (tournee.getEtapes().isEmpty()) {
            resultatTournee.setText("Aucun équipement à maintenir : tout est en bon état !");
        } else {
            StringBuilder sb = new StringBuilder();
            int n = 1;
            for (EquipementUrbain e : tournee.getEtapes()) {
                sb.append(n++).append(". ").append(e.getNom()).append('\n');
            }
            sb.append(String.format("%nDistance totale : %.1f km (retour au dépôt inclus)%n", tournee.getDistanceKm()));
            sb.append(String.format("Sans optimisation : %.1f km  →  gain de %.0f %%",
                    tournee.getDistanceNaiveKm(), tournee.getGainPourcent()));
            resultatTournee.setText(sb.toString());
        }
        dessiner();
    }

    private void executerTournee(AgentMunicipal agent) {
        if (tournee == null || tournee.getEtapes().isEmpty()) {
            resultatTournee.setText("Calculez d'abord une tournée contenant au moins une étape.");
            return;
        }
        int n = service.executerTournee(tournee, agent);
        ajouterJournal("✅ Tournée exécutée : " + n + " intervention(s)");
        resultatTournee.setText(n + " équipement(s) remis en état. Bravo !");
        tournee = null;
        afficherDetail();
        dessiner();
    }

    // ---------------- Cycle de vie ----------------
    @Override
    public void rafraichir() {
        calculerLimites();
        afficherDetail();
        dessiner();
    }

    @Override
    public void fermer() { timeline.stop(); }

    @Override
    public Parent getRoot() { return racine; }
}
