package tn.ecocity.model;

/** Contrat : tout objet disposant d'une position géographique. */
public interface Localisable {
    double getLatitude();
    double getLongitude();

    /** Distance à vol d'oiseau en kilomètres (formule de Haversine). */
    default double distanceVers(Localisable autre) {
        final double r = 6371.0;
        double dLat = Math.toRadians(autre.getLatitude() - getLatitude());
        double dLon = Math.toRadians(autre.getLongitude() - getLongitude());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(getLatitude())) * Math.cos(Math.toRadians(autre.getLatitude()))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
