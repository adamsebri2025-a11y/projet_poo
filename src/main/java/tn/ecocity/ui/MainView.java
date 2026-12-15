package tn.ecocity.ui;

import java.util.LinkedHashMap;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import tn.ecocity.model.Citoyen;
import tn.ecocity.model.Utilisateur;

/** Cadre principal : barre supérieure, menu latéral et zone centrale qui change selon l'écran. */
public class MainView implements Vue {
    private final BorderPane racine = new BorderPane();
    private final Map<String, Vue> vues = new LinkedHashMap<>();

    public MainView(Utilisateur utilisateur, Runnable surDeconnexion) {
        vues.put("📊  Tableau de bord", new DashboardView(utilisateur));
        vues.put("🛰  Carte en direct", new CarteView(utilisateur));
        vues.put("🗺  Équipements", new EquipementsView(utilisateur));
        if (utilisateur instanceof Citoyen citoyen) {
            vues.put("🌱  Mes actions", new ActionsView(citoyen));
        }
        vues.put("⚠  Signalements", new SignalementsView(utilisateur));

        Runnable deconnexion = () -> {
            vues.values().forEach(Vue::fermer); // arrête la simulation
            surDeconnexion.run();
        };
        racine.setTop(creerBarreHaute(utilisateur, deconnexion));
        racine.setLeft(creerMenu());
        racine.getStyleClass().add("fond-app");
    }

    private HBox creerBarreHaute(Utilisateur utilisateur, Runnable surDeconnexion) {
        Label titre = new Label("🌿 ECOCITY");
        titre.getStyleClass().add("titre-barre");
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        Label qui = new Label(utilisateur.getNom() + " – " + utilisateur.getRole());
        qui.getStyleClass().add("utilisateur-barre");
        Button deconnexion = new Button("Déconnexion");
        deconnexion.setOnAction(e -> surDeconnexion.run());
        HBox barre = new HBox(16, titre, espace, qui, deconnexion);
        barre.setAlignment(Pos.CENTER_LEFT);
        barre.setPadding(new Insets(12, 20, 12, 20));
        barre.getStyleClass().add("barre-haute");
        return barre;
    }

    private VBox creerMenu() {
        ToggleGroup groupe = new ToggleGroup();
        VBox menu = new VBox(6);
        menu.setPadding(new Insets(16, 10, 16, 10));
        menu.getStyleClass().add("menu");
        boolean premier = true;
        for (Map.Entry<String, Vue> entree : vues.entrySet()) {
            ToggleButton bouton = new ToggleButton(entree.getKey());
            bouton.setToggleGroup(groupe);
            bouton.setMaxWidth(Double.MAX_VALUE);
            bouton.getStyleClass().add("bouton-menu");
            bouton.setOnAction(e -> {
                if (!bouton.isSelected()) bouton.setSelected(true); // une vue reste toujours active
                afficher(entree.getValue());
            });
            menu.getChildren().add(bouton);
            if (premier) {
                bouton.setSelected(true);
                afficher(entree.getValue());
                premier = false;
            }
        }
        menu.setPrefWidth(210);
        return menu;
    }

    private void afficher(Vue vue) {
        vue.rafraichir();
        racine.setCenter(vue.getRoot());
    }

    @Override
    public Parent getRoot() { return racine; }
}
