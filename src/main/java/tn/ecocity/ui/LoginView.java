package tn.ecocity.ui;

import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import tn.ecocity.model.Utilisateur;
import tn.ecocity.service.EcoCityService;

/** Écran 1 : connexion et inscription d'un citoyen. */
public class LoginView implements Vue {
    private final EcoCityService service = EcoCityService.getInstance();
    private final Consumer<Utilisateur> surConnexion;
    private final StackPane racine = new StackPane();

    private final TextField champNom = new TextField();
    private final TextField champEmail = new TextField();
    private final PasswordField champMotDePasse = new PasswordField();
    private final Button boutonPrincipal = new Button("Se connecter");
    private final Hyperlink lienBascule = new Hyperlink("Pas de compte ? Créer un compte citoyen");
    private final Label message = new Label();
    private boolean modeInscription = false;

    public LoginView(Consumer<Utilisateur> surConnexion) {
        this.surConnexion = surConnexion;
        construire();
    }

    private void construire() {
        Label logo = new Label("🌿");
        logo.setStyle("-fx-font-size: 54px;");
        Label titre = new Label("ECOCITY");
        titre.getStyleClass().add("titre-login");
        Label sousTitre = new Label("Ensemble pour une ville plus durable");
        sousTitre.getStyleClass().add("sous-titre");

        champNom.setPromptText("Nom complet");
        champNom.setVisible(false);
        champNom.setManaged(false);
        champEmail.setPromptText("Adresse e-mail");
        champMotDePasse.setPromptText("Mot de passe");

        boutonPrincipal.getStyleClass().add("bouton-principal");
        boutonPrincipal.setMaxWidth(Double.MAX_VALUE);
        boutonPrincipal.setDefaultButton(true);
        boutonPrincipal.setOnAction(e -> valider());
        lienBascule.setOnAction(e -> basculer());
        message.setWrapText(true);
        message.getStyleClass().add("message-erreur");

        Label aide = new Label("Comptes de démonstration :\n"
                + "Citoyen : amine@ecocity.tn / 1234\n"
                + "Agent : agent@ecocity.tn / admin");
        aide.getStyleClass().add("aide");

        VBox carte = new VBox(12, logo, titre, sousTitre, champNom, champEmail, champMotDePasse,
                boutonPrincipal, lienBascule, message, aide);
        carte.setAlignment(Pos.CENTER);
        carte.setPadding(new Insets(32));
        carte.setMaxWidth(380);
        carte.getStyleClass().add("carte");
        racine.getChildren().add(carte);
        racine.getStyleClass().add("fond-login");
    }

    private void basculer() {
        modeInscription = !modeInscription;
        champNom.setVisible(modeInscription);
        champNom.setManaged(modeInscription);
        boutonPrincipal.setText(modeInscription ? "Créer mon compte" : "Se connecter");
        lienBascule.setText(modeInscription ? "J'ai déjà un compte" : "Pas de compte ? Créer un compte citoyen");
        message.setText("");
    }

    private void valider() {
        try {
            Utilisateur u;
            if (modeInscription) {
                u = service.inscrireCitoyen(champNom.getText(), champEmail.getText(), champMotDePasse.getText());
            } else {
                u = service.authentifier(champEmail.getText(), champMotDePasse.getText())
                        .orElseThrow(() -> new IllegalArgumentException("E-mail ou mot de passe incorrect"));
            }
            surConnexion.accept(u);
        } catch (IllegalArgumentException ex) {
            message.setText(ex.getMessage());
        }
    }

    @Override
    public Parent getRoot() { return racine; }
}
