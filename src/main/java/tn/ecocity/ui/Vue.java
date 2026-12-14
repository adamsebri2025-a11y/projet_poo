package tn.ecocity.ui;

import javafx.scene.Parent;

/** Contrat commun des écrans de l'application. */
public interface Vue {
    Parent getRoot();

    /** Recharge les données affichées (appelé à chaque navigation). */
    default void rafraichir() { }

    /** Libère les ressources (timers...) quand l'utilisateur se déconnecte. */
    default void fermer() { }
}
