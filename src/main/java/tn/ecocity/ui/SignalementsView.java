package tn.ecocity.ui;

import java.util.List;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import tn.ecocity.model.AgentMunicipal;
import tn.ecocity.model.Citoyen;
import tn.ecocity.model.EquipementUrbain;
import tn.ecocity.model.Signalement;
import tn.ecocity.model.Utilisateur;
import tn.ecocity.service.EcoCityService;

/** Écran 5 : un citoyen signale un problème, un agent municipal le prend en charge puis le résout. */
public class SignalementsView implements Vue {
    private final EcoCityService service = EcoCityService.getInstance();
    private final Utilisateur utilisateur;
    private final HBox racine = new HBox(24);
    private final TableView<Signalement> table = new TableView<>();
    private final Label message = new Label();
    private final ComboBox<EquipementUrbain> comboEquipement = new ComboBox<>();
    private final TextField champTitre = new TextField();
    private final TextArea champDescription = new TextArea();

    public SignalementsView(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        construire();
    }

    private void construire() {
        Label titre = new Label("Signalements");
        titre.getStyleClass().add("titre-page");

        TableColumn<Signalement, String> cId = new TableColumn<>("N°");
        cId.setCellValueFactory(d -> new SimpleStringProperty("#" + d.getValue().getId()));
        cId.setPrefWidth(50);
        TableColumn<Signalement, String> cTitre = new TableColumn<>("Titre");
        cTitre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitre()));
        cTitre.setPrefWidth(190);
        TableColumn<Signalement, String> cEq = new TableColumn<>("Équipement");
        cEq.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getEquipement() == null ? "—" : d.getValue().getEquipement().getNom()));
        cEq.setPrefWidth(190);
        TableColumn<Signalement, String> cAuteur = new TableColumn<>("Auteur");
        cAuteur.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAuteur().getNom()));
        cAuteur.setPrefWidth(130);
        TableColumn<Signalement, String> cStatut = new TableColumn<>("Statut");
        cStatut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatut().toString()));
        cStatut.setPrefWidth(90);
        TableColumn<Signalement, String> cDate = new TableColumn<>("Date");
        cDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDateCreation().toString()));
        cDate.setPrefWidth(90);
        table.getColumns().addAll(cId, cTitre, cEq, cAuteur, cStatut, cDate);
        table.setPlaceholder(new Label("Aucun signalement"));
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox droite = new VBox(12, titre, table);
        if (utilisateur instanceof AgentMunicipal agent) {
            Button prendre = new Button("Prendre en charge");
            prendre.setOnAction(e -> traiter(agent, false));
            Button resoudre = new Button("✔ Marquer comme résolu");
            resoudre.getStyleClass().add("bouton-principal");
            resoudre.setOnAction(e -> traiter(agent, true));
            droite.getChildren().add(new HBox(10, prendre, resoudre));
        }
        droite.getChildren().add(message);
        HBox.setHgrow(droite, Priority.ALWAYS);

        racine.setPadding(new Insets(22));
        if (utilisateur instanceof Citoyen citoyen) {
            racine.getChildren().add(creerFormulaire(citoyen));
        }
        racine.getChildren().add(droite);
    }

    private Node creerFormulaire(Citoyen citoyen) {
        Label t = new Label("Signaler un problème");
        t.getStyleClass().add("titre-section");
        comboEquipement.setPromptText("Équipement concerné (facultatif)");
        comboEquipement.setMaxWidth(Double.MAX_VALUE);
        champTitre.setPromptText("Titre");
        champDescription.setPromptText("Décrivez le problème...");
        champDescription.setPrefRowCount(5);
        champDescription.setWrapText(true);
        Button envoyer = new Button("Envoyer le signalement");
        envoyer.getStyleClass().add("bouton-principal");
        envoyer.setMaxWidth(Double.MAX_VALUE);
        envoyer.setOnAction(e -> {
            try {
                service.creerSignalement(champTitre.getText(), champDescription.getText(),
                        comboEquipement.getValue(), citoyen);
                champTitre.clear();
                champDescription.clear();
                comboEquipement.setValue(null);
                rafraichir();
                message.setText("Merci ! Votre signalement a été transmis.");
            } catch (IllegalArgumentException ex) {
                message.setText(ex.getMessage());
            }
        });
        VBox form = new VBox(8, t, comboEquipement, champTitre, champDescription, envoyer);
        form.setPrefWidth(300);
        form.setMinWidth(300);
        form.setPadding(new Insets(18));
        form.getStyleClass().add("carte");
        return form;
    }

    private void traiter(AgentMunicipal agent, boolean resoudre) {
        Signalement s = table.getSelectionModel().getSelectedItem();
        if (s == null) {
            message.setText("Sélectionnez un signalement.");
            return;
        }
        try {
            if (resoudre) {
                s.resoudre();
                message.setText("Signalement #" + s.getId() + " résolu (équipement remis en état si concerné).");
            } else {
                s.prendreEnCharge(agent);
                message.setText("Signalement #" + s.getId() + " pris en charge.");
            }
            table.refresh();
        } catch (IllegalStateException ex) {
            message.setText(ex.getMessage());
        }
    }

    @Override
    public void rafraichir() {
        List<Signalement> liste = (utilisateur instanceof Citoyen c)
                ? service.getSignalementsDe(c) : service.getSignalements();
        table.getItems().setAll(liste);
        comboEquipement.getItems().setAll(service.getEquipements());
        message.setText("");
    }

    @Override
    public Parent getRoot() { return racine; }
}
