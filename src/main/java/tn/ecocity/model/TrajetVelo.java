package tn.ecocity.model;

public class TrajetVelo extends Trajet {
    public TrajetVelo(double distanceKm, String description) {
        super(distanceKm, description);
    }

    @Override public String getType() { return "Trajet à vélo"; }
    @Override public int calculerPoints() { return (int) Math.round(getDistanceKm() * 5); }
}
