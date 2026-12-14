package tn.ecocity.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import tn.ecocity.model.AgentMunicipal;
import tn.ecocity.model.EquipementUrbain;
import tn.ecocity.model.Position;
import tn.ecocity.model.Utilisateur;
import tn.ecocity.service.EcoCityService;

/** Écran 3 : consultation, recherche, équipement le plus proche et maintenance. */
public class EquipementsView implements Vue {
    private static final String TOUS = "Tous les types";

    private final EcoCityService service = EcoCityService.getInstance();
    private final Utilisateur utilisateur;
    private final VBox racine = new VBox(12);
    private final ObservableList<EquipementUrbain> donnees = FXCollections.observableArrayList();
    private final FilteredList<EquipementUrbain> filtre = new FilteredList<>(donnees, e -> true);
    private final TableView<EquipementUrbain> table = new TableView<>();
    private final ComboBox<String> comboType = new ComboBox<>();
    private final TextField champRecherche = new TextField();
    private final ComboBox<Position> comboPosition = new ComboBox<>();
    private final Label message = new Label();

    public EquipementsView(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        construire();
    }

    private void construire() {
        Label titre = new Label("Équipements urbains durables");
        titre.getStyleClass().add("titre-page");

        comboType.setOnAction(e -> appliquerFiltre());
        champRecherche.setPromptText("🔍 Rechercher (nom, quartier)...");
        champRecherche.textProperty().addListener((o, a, b) -> appliquerFiltre());

        comboPosition.getItems().setAll(service.getLieuxReference());
        comboPosition.setPromptText("Ma position");
        Button boutonProche = new Button("📍 Le plus proche");
        boutonProche.setOnAction(e -> trouverLePlusProche());
        HBox barreRecherche = new HBox(10, comboType, champRecherche, comboPosition, boutonProche);
        barreRecherche.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(champRecherche, Priority.ALWAYS);

        table.getColumns().add(colonne("ID", 80, e -> e.getId()));
        table.getColumns().add(colonne("Type", 160, e -> e.getType()));
        table.getColumns().add(colonne("Nom", 220, e -> e.getNom()));
        table.getColumns().add(colonne("Quartier", 110, e -> e.getQuartier()));
        table.getColumns().add(colonne("Utilisation", 90, e -> String.format("%.0f %%", e.getTauxUtilisation())));
        table.getColumns().add(colonne("État", 90, e -> e.isEnService() ? e.getEtatMaintenance() : "Hors service"));
        table.getColumns().add(colonne("Détails", 320, e -> e.getDetails()));
        SortedList<EquipementUrbain> tri = new SortedList<>(filtre);
        tri.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(tri);
        table.setPlaceholder(new Label("Aucun équipement ne correspond à la recherche"));
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(EquipementUrbain item, boolean vide) {
                super.updateItem(item, vide);
                getStyleClass().remove("ligne-alerte");
                if (!vide && item != null && item.necessiteMaintenance()) getStyleClass().add("ligne-alerte");
            }
        });
        VBox.setVgrow(table, Priority.ALWAYS);

        List<javafx.scene.Node> bas = new ArrayList<>();
        if (utilisateur.peutGererEquipements() && utilisateur instanceof AgentMunicipal agent) {
            Button maintenir = new Button("🔧 Maintenance de la sélection");
            maintenir.getStyleClass().add("bouton-principal");
            maintenir.setOnAction(e -> maintenirSelection(agent));
            Button toutMaintenir = new Button("🔧 Tout maintenir");
            toutMaintenir.setOnAction(e -> {
                int n = service.maintenirTout(agent);
                table.refresh();
                message.setText(n + " équipement(s) remis en état.");
            });
            bas.add(maintenir);
            bas.add(toutMaintenir);
        }
        Label legende = new Label("Les lignes en orange nécessitent une intervention.");
        legende.getStyleClass().add("aide");
        bas.add(legende);
        HBox barreBas = new HBox(10);
        barreBas.setAlignment(Pos.CENTER_LEFT);
        barreBas.getChildren().addAll(bas);

        racine.setPadding(new Insets(22));
        racine.getChildren().addAll(titre, barreRecherche, table, barreBas, message);
    }

    private TableColumn<EquipementUrbain, String> colonne(String nom, double largeur,
            java.util.function.Function<EquipementUrbain, String> extracteur) {
        TableColumn<EquipementUrbain, String> c = new TableColumn<>(nom);
        c.setCellValueFactory(d -> new SimpleStringProperty(extracteur.apply(d.getValue())));
        c.setPrefWidth(largeur);
        return c;
    }

    private void appliquerFiltre() {
        String type = comboType.getValue();
        String texte = champRecherche.getText() == null ? "" : champRecherche.getText().trim().toLowerCase();
        filtre.setPredicate(e ->
                (type == null || type.equals(TOUS) || e.getType().equals(type))
                && (texte.isEmpty() || e.getNom().toLowerCase().contains(texte)
                    || e.getQuartier().toLowerCase().contains(texte)));
    }

    private void trouverLePlusProche() {
        Position pos = comboPosition.getValue();
        if (pos == null) {
            message.setText("Choisissez d'abord votre position.");
            return;
        }
        String type = comboType.getValue();
        String typeFiltre = (type == null || type.equals(TOUS)) ? null : type;
        Optional<EquipementUrbain> proche = service.equipementLePlusProche(pos, typeFiltre);
        if (proche.isPresent()) {
            EquipementUrbain e = proche.get();
            champRecherche.clear();
            if (!filtre.contains(e)) comboType.setValue(TOUS);
            table.getSelectionModel().select(e);
            table.scrollTo(e);
            message.setText(String.format("Le plus proche de « %s » : %s (%s), à %.2f km.",
                    pos, e.getNom(), e.getType(), e.distanceVers(pos)));
        } else {
            message.setText("Aucun équipement en service pour ce type.");
        }
    }

    private void maintenirSelection(AgentMunicipal agent) {
        EquipementUrbain e = table.getSelectionModel().getSelectedItem();
        if (e == null) {
            message.setText("Sélectionnez un équipement.");
            return;
        }
        if (!e.necessiteMaintenance()) {
            message.setText(e.getNom() + " est déjà en bon état.");
            return;
        }
        e.effectuerMaintenance();
        agent.incrementerInterventions();
        table.refresh();
        message.setText("Maintenance effectuée sur " + e.getNom() + ".");
    }

    @Override
    public void rafraichir() {
        donnees.setAll(service.getEquipements());
        List<String> types = new ArrayList<>();
        types.add(TOUS);
        types.addAll(service.getTypesEquipements());
        String courant = comboType.getValue();
        comboType.getItems().setAll(types);
        comboType.setValue(courant == null ? TOUS : courant);
        appliquerFiltre();
        message.setText("");
    }

    @Override
    public Parent getRoot() { return racine; }
}
