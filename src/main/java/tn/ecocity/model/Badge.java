package tn.ecocity.model;

import java.util.function.Predicate;

/** Badges de gamification : chaque constante porte sa propre condition d'obtention. */
public enum Badge {
    PREMIER_PAS("🌱", "Premier pas", "Enregistrer une première action", c -> !c.getActions().isEmpty()),
    RECYCLEUR("♻", "Recycleur", "Recycler 10 kg de déchets", c -> c.getTotalRecycleKg() >= 10),
    CYCLISTE("🚴", "Cycliste", "Parcourir 30 km à vélo", c -> c.getTotalKmVelo() >= 30),
    COVOITUREUR("🚗", "Covoitureur", "Réaliser un covoiturage", c -> c.getKmCovoiturage() > 0),
    GARDIEN_CLIMAT("🌍", "Gardien du climat", "Éviter 25 kg de CO₂", c -> c.getCO2Total() >= 25),
    CHAMPION("🏆", "Éco-champion", "Atteindre 500 points", c -> c.getPoints() >= 500);

    private final String emoji;
    private final String libelle;
    private final String description;
    private final Predicate<Citoyen> condition;

    Badge(String emoji, String libelle, String description, Predicate<Citoyen> condition) {
        this.emoji = emoji;
        this.libelle = libelle;
        this.description = description;
        this.condition = condition;
    }

    public boolean estObtenuPar(Citoyen c) { return condition.test(c); }
    public String getEmoji() { return emoji; }
    public String getLibelle() { return libelle; }
    public String getDescription() { return description; }

    @Override
    public String toString() { return emoji + " " + libelle; }
}
