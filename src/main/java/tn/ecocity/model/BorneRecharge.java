package tn.ecocity.model;

import java.util.Random;

/** Niveau 3 : borne de recharge pour véhicules électriques. */
public class BorneRecharge extends StationMobilite {
    private final double puissanceKw;

    public BorneRecharge(String nom, String quartier, double lat, double lon,
                         int nbPrises, int prisesLibres, double puissanceKw) {
        super("BR", nom, quartier, lat, lon, nbPrises, prisesLibres);
        if (puissanceKw <= 0) throw new IllegalArgumentException("Puissance invalide");
        this.puissanceKw = puissanceKw;
    }

    public double getPuissanceKw() { return puissanceKw; }

    /** Durée estimée (en minutes) pour recharger une énergie donnée en kWh. */
    public double estimerDureeMinutes(double kwh) { return kwh / puissanceKw * 60; }

    @Override public String getType() { return "Borne de recharge"; }

    @Override
    public void simulerEvolution(Random rnd) {
        super.simulerEvolution(rnd);
        if (rnd.nextDouble() < 0.03) setEnService(false); // coupure de la borne
    }

    @Override
    public String getDetails() {
        return getDisponibles() + "/" + getCapacite() + " prises libres – " + puissanceKw + " kW";
    }

    @Override
    public boolean necessiteMaintenance() { return !isEnService(); }

    @Override
    public void effectuerMaintenance() { setEnService(true); }
}
