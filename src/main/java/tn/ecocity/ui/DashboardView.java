package tn.ecocity.ui;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;
import javafx.scene.layout.VBox;
import tn.ecocity.export.RapportPdf;
import tn.ecocity.model.Citoyen;
import tn.ecocity.model.StatutSignalement;
import tn.ecocity.model.Utilisateur;
import tn.ecocity.service.EcoCityService;

/** Écran 2 : indicateurs clés, utilisation des équipements et classement des citoyens. */
public class DashboardView implements Vue {
    private final EcoCityService service = EcoCityService.getInstance();
    private final Utilisateur utilisateur;
    private final Label messageExport = new Label();
    private final VBox racine = new VBox(18);
    private final HBox kpis = new HBox(16);
    private final BarChart<String, Number> graphique;
    private final TableView<Citoyen> classement = new TableView<>();

    public DashboardView(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        CategoryAxis axeX = new CategoryAxis();
        NumberAxis axeY = new NumberAxis(0, 100, 20);
        axeY.setLabel("Utilisation moyenne (%)");
        graphique = new BarChart<>(axeX, axeY);
        graphique.setLegendVisible(false);
        graphique.setTitle("Utilisation des équipements par type");
        graphique.setPrefHeight(300);

        TableColumn<Citoyen, String> cNom = new TableColumn<>("Citoyen");
        cNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNom()));
        TableColumn<Citoyen, String> cNiveau = new TableColumn<>("Niveau");
        cNiveau.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNiveau()));
        TableColumn<Citoyen, String> cPoints = new TableColumn<>("Points");
        cPoints.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getPoints())));
        TableColumn<Citoyen, String> cCo2 = new TableColumn<>("CO₂ évité (kg)");
        cCo2.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getCO2Total())));
        classement.getColumns().addAll(cNom, cNiveau, cPoints, cCo2);
        classement.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        classement.setPlaceholder(new Label("Aucun citoyen"));

        Label titre = new Label("Tableau de bord");
        titre.getStyleClass().add("titre-page");
        Label titreClassement = new Label("🏆 Classement éco-citoyen");
        titreClassement.getStyleClass().add("titre-section");

        VBox colGraphique = new VBox(8, graphique);
        VBox colClassement = new VBox(8, titreClassement, classement);
        HBox.setHgrow(colGraphique, Priority.ALWAYS);
        HBox.setHgrow(colClassement, Priority.ALWAYS);
        VBox.setVgrow(classement, Priority.ALWAYS);
        HBox bas = new HBox(20, colGraphique, colClassement);
        VBox.setVgrow(bas, Priority.ALWAYS);

        racine.setPadding(new Insets(22));
        Button exporter = new Button("📄 Exporter en PDF");
        exporter.getStyleClass().add("bouton-principal");
        exporter.setOnAction(e -> exporterPdf());
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox entete = new HBox(12, titre, espace, exporter);
        entete.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        messageExport.setWrapText(true);

        racine.getChildren().addAll(entete, messageExport, kpis, bas);
    }

    /** Demande l'emplacement du fichier puis génère le rapport PDF. */
    private void exporterPdf() {
        FileChooser choix = new FileChooser();
        choix.setTitle("Enregistrer le rapport PDF");
        choix.getExtensionFilters().add(new FileChooser.ExtensionFilter("Document PDF", "*.pdf"));
        choix.setInitialFileName("rapport_ecocity.pdf");
        File fichier = choix.showSaveDialog(racine.getScene().getWindow());
        if (fichier == null) return; // annulé par l'utilisateur
        try {
            RapportPdf.generer(service, utilisateur, fichier.toPath());
            messageExport.setStyle("-fx-text-fill: #2e7d32;");
            messageExport.setText("✔ Rapport enregistré : " + fichier.getAbsolutePath());
        } catch (IOException ex) {
            messageExport.setStyle("-fx-text-fill: #c62828;");
            messageExport.setText("Erreur lors de l'export : " + ex.getMessage());
        }
    }

    private VBox carteKpi(String valeur, String libelle) {
        Label v = new Label(valeur);
        v.getStyleClass().add("kpi-valeur");
        Label l = new Label(libelle);
        l.getStyleClass().add("kpi-libelle");
        VBox carte = new VBox(4, v, l);
        carte.getStyleClass().add("carte-kpi");
        HBox.setHgrow(carte, Priority.ALWAYS);
        carte.setMaxWidth(Double.MAX_VALUE);
        return carte;
    }

    @Override
    public void rafraichir() {
        long enService = service.getEquipements().stream().filter(e -> e.isEnService()).count();
        kpis.getChildren().setAll(
                carteKpi(enService + " / " + service.getEquipements().size(), "Équipements en service"),
                carteKpi(String.valueOf(service.getEquipementsAMaintenir().size()), "À maintenir"),
                carteKpi(String.format("%.1f kg", service.getCO2TotalVille()), "CO₂ évité par les citoyens"),
                carteKpi(String.valueOf(service.compterSignalements(StatutSignalement.OUVERT)), "Signalements ouverts"));

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (Map.Entry<String, Double> e : service.getUtilisationMoyenneParType().entrySet()) {
            serie.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
        }
        graphique.getData().setAll(serie);
        classement.getItems().setAll(service.getClassement());
    }

    @Override
    public Parent getRoot() { return racine; }
}
