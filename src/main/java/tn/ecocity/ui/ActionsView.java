package tn.ecocity.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import tn.ecocity.model.ActionEcologique;
import tn.ecocity.model.ActionRecyclage;
import tn.ecocity.model.Badge;
import tn.ecocity.model.Citoyen;
import tn.ecocity.model.Covoiturage;
import tn.ecocity.model.TrajetVelo;
import tn.ecocity.model.TypeDechet;

/** Écran 4 : enregistrement des actions éco-citoyennes et calcul de l'impact. */
public class ActionsView implements Vue {
    private static final String RECYCLAGE = "Recyclage";
    private static final String VELO = "Trajet à vélo";
    private static final String COVOIT = "Covoiturage";

    private final Citoyen citoyen;
    private final HBox racine = new HBox(24);
    private final ComboBox<String> comboType = new ComboBox<>();
    private final ComboBox<TypeDechet> comboDechet = new ComboBox<>();
    private final TextField champQuantite = new TextField();
    private final Label libelleQuantite = new Label("Poids (kg)");
    private final Spinner<Integer> spinPassagers = new Spinner<>(1, 6, 1);
    private final Label libellePassagers = new Label("Passagers");
    private final TextField champDescription = new TextField();
    private final Label apercu = new Label();
    private final Label message = new Label();
    private final Label resume = new Label();
    private final TableView<ActionEcologique> table = new TableView<>();
    private final FlowPane zoneBadges = new FlowPane(8, 8);

    public ActionsView(Citoyen citoyen) {
        this.citoyen = citoyen;
        construire();
    }

    private void construire() {
        Label titreForm = new Label("Nouvelle action");
        titreForm.getStyleClass().add("titre-section");

        comboType.getItems().addAll(RECYCLAGE, VELO, COVOIT);
        comboType.setValue(RECYCLAGE);
        comboType.setMaxWidth(Double.MAX_VALUE);
        comboType.setOnAction(e -> adapterFormulaire());
        comboDechet.getItems().addAll(TypeDechet.values());
        comboDechet.setValue(TypeDechet.PLASTIQUE);
        comboDechet.setMaxWidth(Double.MAX_VALUE);
        comboDechet.setOnAction(e -> mettreAJourApercu());
        champQuantite.setPromptText("ex : 2.5");
        champQuantite.textProperty().addListener((o, a, b) -> mettreAJourApercu());
        spinPassagers.valueProperty().addListener((o, a, b) -> mettreAJourApercu());
        champDescription.setPromptText("Description (facultatif)");
        apercu.getStyleClass().add("apercu");
        apercu.setWrapText(true);
        message.setWrapText(true);

        Button enregistrer = new Button("Enregistrer l'action");
        enregistrer.getStyleClass().add("bouton-principal");
        enregistrer.setMaxWidth(Double.MAX_VALUE);
        enregistrer.setOnAction(e -> enregistrer());

        VBox formulaire = new VBox(8, titreForm, new Label("Type d'action"), comboType,
                new Label("Type de déchet"), comboDechet, libelleQuantite, champQuantite,
                libellePassagers, spinPassagers, new Label("Description"), champDescription,
                apercu, enregistrer, message);
        formulaire.setPrefWidth(320);
        formulaire.setMinWidth(320);
        formulaire.getStyleClass().add("carte");
        formulaire.setPadding(new Insets(18));

        Label titre = new Label("Mes actions éco-citoyennes");
        titre.getStyleClass().add("titre-page");
        resume.getStyleClass().add("kpi-libelle");

        TableColumn<ActionEcologique, String> cDate = new TableColumn<>("Date");
        cDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDate().toString()));
        TableColumn<ActionEcologique, String> cType = new TableColumn<>("Action");
        cType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType()));
        cType.setPrefWidth(200);
        TableColumn<ActionEcologique, String> cQte = new TableColumn<>("Quantité");
        cQte.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getQuantite()));
        TableColumn<ActionEcologique, String> cCo2 = new TableColumn<>("CO₂ évité");
        cCo2.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f kg", d.getValue().calculerCO2Economise())));
        TableColumn<ActionEcologique, String> cPts = new TableColumn<>("Points");
        cPts.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().calculerPoints())));
        TableColumn<ActionEcologique, String> cDesc = new TableColumn<>("Description");
        cDesc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));
        cDesc.setPrefWidth(200);
        table.getColumns().addAll(cDate, cType, cQte, cCo2, cPts, cDesc);
        table.setPlaceholder(new Label("Aucune action enregistrée pour le moment"));
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox droite = new VBox(12, titre, resume, zoneBadges, table);
        HBox.setHgrow(droite, Priority.ALWAYS);
        racine.setPadding(new Insets(22));
        racine.getChildren().addAll(formulaire, droite);
        adapterFormulaire();
    }

    private void adapterFormulaire() {
        String type = comboType.getValue();
        boolean recyclage = RECYCLAGE.equals(type);
        boolean covoit = COVOIT.equals(type);
        comboDechet.setDisable(!recyclage);
        spinPassagers.setDisable(!covoit);
        libellePassagers.setDisable(!covoit);
        libelleQuantite.setText(recyclage ? "Poids (kg)" : "Distance (km)");
        mettreAJourApercu();
    }

    /** Construit l'action correspondant au formulaire : le type exact dépend du choix de l'utilisateur. */
    private ActionEcologique construireAction() {
        double quantite;
        try {
            quantite = Double.parseDouble(champQuantite.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Saisissez une valeur numérique valide");
        }
        if (!Double.isFinite(quantite)) {
    throw new IllegalArgumentException("Saisissez une valeur numérique valide");
}
        String description = champDescription.getText();
        return switch (comboType.getValue()) {
            case RECYCLAGE -> new ActionRecyclage(comboDechet.getValue(), quantite, description);
            case VELO -> new TrajetVelo(quantite, description);
            default -> new Covoiturage(quantite, spinPassagers.getValue(), description);
        };
    }

    private void mettreAJourApercu() {
        try {
            ActionEcologique a = construireAction(); // polymorphisme : on ne connaît que le type parent
            apercu.setText("Impact estimé : " + a.getResumeImpact());
        } catch (IllegalArgumentException e) {
            apercu.setText("Impact estimé : —");
        }
    }

    private void enregistrer() {
        try {
            ActionEcologique action = construireAction();
            citoyen.enregistrerAction(action);
            message.setStyle("-fx-text-fill: #2e7d32;");
            message.setText("Action enregistrée : +" + action.calculerPoints() + " points !");
            champQuantite.clear();
            champDescription.clear();
            rafraichir();
        } catch (IllegalArgumentException e) {
            message.setStyle("-fx-text-fill: #c62828;");
            message.setText(e.getMessage());
        }
    }

    @Override
    public void rafraichir() {
        table.getItems().setAll(citoyen.getActions());
        resume.setText(String.format("%d points  •  %.2f kg de CO₂ évités  •  Niveau : %s",
                citoyen.getPoints(), citoyen.getCO2Total(), citoyen.getNiveau()));
        zoneBadges.getChildren().clear();
        for (Badge b : Badge.values()) {
            boolean obtenu = b.estObtenuPar(citoyen);
            Label chip = new Label(b.getEmoji() + " " + b.getLibelle());
            chip.setStyle("-fx-padding: 5 12; -fx-background-radius: 16; -fx-font-weight: bold; "
                    + (obtenu ? "-fx-background-color: #c8e6c9; -fx-text-fill: #1b5e20;"
                              : "-fx-background-color: #eceff1; -fx-text-fill: #90a4ae;"));
            Tooltip.install(chip, new Tooltip(b.getDescription() + (obtenu ? " ✔" : " (à débloquer)")));
            zoneBadges.getChildren().add(chip);
        }
    }

    @Override
    public Parent getRoot() { return racine; }
}
