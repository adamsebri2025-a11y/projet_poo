package tn.ecocity.model;

/** Lieu de référence (quartier, position de l'utilisateur) : implémente Localisable. */
public class Position implements Localisable {
    private final String nom;
    private final double latitude;
    private final double longitude;

    public Position(String nom, double latitude, double longitude) {
        this.nom = nom;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getNom() { return nom; }
    @Override public double getLatitude() { return latitude; }
    @Override public double getLongitude() { return longitude; }
    @Override public String toString() { return nom; }
}
