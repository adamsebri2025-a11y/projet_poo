package tn.ecocity.model;

import java.util.Random;

/** Niveau 3 : station de vélos en libre-service. */
public class StationVelo extends StationMobilite {
    private int velosEnPanne;

    public StationVelo(String nom, String quartier, double lat, double lon, int capacite, int velosDisponibles) {
        super("SV", nom, quartier, lat, lon, capacite, velosDisponibles);
    }

    public int getVelosEnPanne() { return velosEnPanne; }

    /** Marque un vélo disponible comme étant en panne. */
    public void signalerPanne() {
        if (getDisponibles() == 0) throw new IllegalStateException("Aucun vélo disponible à signaler");
        setDisponibles(getDisponibles() - 1);
        velosEnPanne++;
    }

    @Override protected int getHorsService() { return velosEnPanne; }

    @Override
    public void simulerEvolution(Random rnd) {
        super.simulerEvolution(rnd);
        if (rnd.nextDouble() < 0.06 && getDisponibles() > 0) signalerPanne(); // panne aléatoire
    }
    @Override public String getType() { return "Station de vélos"; }

    @Override
    public String getDetails() {
        return getDisponibles() + " vélos dispo, " + velosEnPanne + " en panne, " + getPlacesLibres() + " places libres";
    }

    @Override
    public boolean necessiteMaintenance() { return velosEnPanne > 0; }

    @Override
    public void effectuerMaintenance() {
        setDisponibles(getDisponibles() + velosEnPanne);
        velosEnPanne = 0;
    }
}
