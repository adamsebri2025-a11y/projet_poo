package tn.ecocity.model;

public class Covoiturage extends Trajet {
    private final int nbPassagers;

    public Covoiturage(double distanceKm, int nbPassagers, String description) {
        super(distanceKm, description);
        if (nbPassagers < 1) throw new IllegalArgumentException("Au moins un passager");
        this.nbPassagers = nbPassagers;
    }

    public int getNbPassagers() { return nbPassagers; }

    @Override public String getType() { return "Covoiturage (" + nbPassagers + " passager(s))"; }

    /** Chaque passager évite un trajet individuel en voiture. */
    @Override
    public double calculerCO2Economise() { return super.calculerCO2Economise() * nbPassagers; }

    @Override
    public int calculerPoints() { return (int) Math.round(getDistanceKm() * 3 * nbPassagers); }
}
