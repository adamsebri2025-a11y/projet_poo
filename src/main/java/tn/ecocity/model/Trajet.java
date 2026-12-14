package tn.ecocity.model;

/** Niveau 2 : action de déplacement durable, définie par une distance. */
public abstract class Trajet extends ActionEcologique {
    /** kg de CO2 émis par km en voiture thermique individuelle (valeur indicative). */
    public static final double CO2_VOITURE_PAR_KM = 0.21;
    private final double distanceKm;

    protected Trajet(double distanceKm, String description) {
        super(description);
        if (distanceKm <= 0) throw new IllegalArgumentException("La distance doit être positive");
        this.distanceKm = distanceKm;
    }

    public double getDistanceKm() { return distanceKm; }

    @Override public String getQuantite() { return String.format("%.1f km", distanceKm); }

    @Override public double calculerCO2Economise() { return distanceKm * CO2_VOITURE_PAR_KM; }
}
