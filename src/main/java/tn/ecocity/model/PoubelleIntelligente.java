package tn.ecocity.model;

import java.util.Random;

/** Niveau 3 : poubelle connectée dotée d'une batterie. */
public class PoubelleIntelligente extends PointCollecte {
    private final TypeDechet typeDechet;
    private int batteriePourcent;

    public PoubelleIntelligente(String nom, String quartier, double lat, double lon,
                                int capaciteLitres, TypeDechet typeDechet) {
        super("PB", nom, quartier, lat, lon, capaciteLitres);
        this.typeDechet = typeDechet;
        this.batteriePourcent = 100;
    }

    public TypeDechet getTypeDechet() { return typeDechet; }
    public int getBatteriePourcent() { return batteriePourcent; }

    public void setBatteriePourcent(int valeur) {
        if (valeur < 0 || valeur > 100) throw new IllegalArgumentException("Batterie entre 0 et 100");
        this.batteriePourcent = valeur;
    }

    @Override public String getType() { return "Poubelle intelligente"; }

    @Override
    public void simulerEvolution(Random rnd) {
        super.simulerEvolution(rnd);
        batteriePourcent = Math.max(0, batteriePourcent - rnd.nextInt(3)); // la batterie se décharge
    }

    @Override
    public String getDetails() {
        return typeDechet + " – " + getNiveauLitres() + "/" + getCapaciteLitres() + " L – batterie " + batteriePourcent + " %";
    }

    @Override
    public boolean necessiteMaintenance() { return super.necessiteMaintenance() || batteriePourcent < 20; }

    @Override
    public void effectuerMaintenance() {
        super.effectuerMaintenance();
        batteriePourcent = 100;
    }
}
