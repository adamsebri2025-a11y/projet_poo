package tn.ecocity.ui;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import tn.ecocity.model.Utilisateur;

public class MainApp extends Application {
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setTitle("ECOCITY – Ville durable");
        afficherConnexion();
        stage.show();
    }

    private void afficherConnexion() {
        LoginView login = new LoginView(this::ouvrirApplication);
        changerScene(login.getRoot(), 460, 620);
    }

    private void ouvrirApplication(Utilisateur utilisateur) {
        MainView main = new MainView(utilisateur, this::afficherConnexion);
        changerScene(main.getRoot(), 1150, 720);
    }

    private void changerScene(Parent racine, double largeur, double hauteur) {
        Scene scene = new Scene(racine, largeur, hauteur);
        java.net.URL css = getClass().getResource("/style.css"); // facultatif : l'application fonctionne sans
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
