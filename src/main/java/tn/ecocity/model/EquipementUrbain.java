package tn.ecocity.model;

import java.time.LocalDate;
import java.util.Random;

/**
 * Classe racine (niveau 1) de la hiérarchie des équipements urbains durables.
 * Encapsulation : tous les attributs sont privés, accessibles via getters/setters contrôlés.
 */
public abstract class EquipementUrbain implements Localisable, Maintenable {
    private static int compteur = 0;

    private final String id;
    private String nom;
    private String quartier;
    private final double latitude;
    private final double longitude;
    private boolean enService;
    private final LocalDate dateInstallation;

    protected EquipementUrbain(String prefixe, String nom, String quartier, double latitude, double longitude) {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Coordonnées GPS invalides");
        }
        this.id = prefixe + "-" + String.format("%03d", ++compteur);
        setNom(nom);
        setQuartier(quartier);
        this.latitude = latitude;
        this.longitude = longitude;
        this.enService = true;
        this.dateInstallation = LocalDate.now();
    }

    /** Libellé du type d'équipement (redéfini dans chaque sous-classe). */
    public abstract String getType();

    /** Description spécifique (redéfinie dans chaque sous-classe). */
    public abstract String getDetails();

    /** Taux d'utilisation en pourcentage, entre 0 et 100. */
    public abstract double getTauxUtilisation();

    /** Fait évoluer l'équipement d'un pas de simulation (remplissage, pannes...). Redéfinie par chaque famille. */
    public abstract void simulerEvolution(Random rnd);

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getQuartier() { return quartier; }
    public boolean isEnService() { return enService; }
    public LocalDate getDateInstallation() { return dateInstallation; }
    @Override public double getLatitude() { return latitude; }
    @Override public double getLongitude() { return longitude; }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire");
        this.nom = nom.trim();
    }

    public void setQuartier(String quartier) {
        if (quartier == null || quartier.isBlank()) throw new IllegalArgumentException("Le quartier est obligatoire");
        this.quartier = quartier.trim();
    }

    public void setEnService(boolean enService) { this.enService = enService; }

    @Override
    public String toString() { return id + " – " + nom; }
}
