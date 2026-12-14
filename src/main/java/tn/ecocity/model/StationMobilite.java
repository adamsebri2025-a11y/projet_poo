package tn.ecocity.model;

import java.util.Random;

/** Niveau 2 : station de mobilité douce (vélos, bornes de recharge...). */
public abstract class StationMobilite extends EquipementUrbain {
    private final int capacite;
    private int disponibles;

    protected StationMobilite(String prefixe, String nom, String quartier, double lat, double lon,
                              int capacite, int disponibles) {
        super(prefixe, nom, quartier, lat, lon);
        if (capacite <= 0) throw new IllegalArgumentException("La capacité doit être positive");
        if (disponibles < 0 || disponibles > capacite) throw new IllegalArgumentException("Disponibilité invalide");
        this.capacite = capacite;
        this.disponibles = disponibles;
    }

    public int getCapacite() { return capacite; }
    public int getDisponibles() { return disponibles; }

    protected void setDisponibles(int disponibles) { this.disponibles = disponibles; }

    /** Véhicules immobilisés et occupant un emplacement (0 par défaut, redéfini si besoin). */
    protected int getHorsService() { return 0; }

    public int getPlacesLibres() { return capacite - disponibles - getHorsService(); }

    public void emprunter() {
        if (!isEnService()) throw new IllegalStateException("Station hors service");
        if (disponibles == 0) throw new IllegalStateException("Aucun véhicule disponible");
        disponibles--;
    }

    public void restituer() {
        if (getPlacesLibres() <= 0) throw new IllegalStateException("Aucune place libre");
        disponibles++;
    }

    @Override
    public double getTauxUtilisation() { return 100.0 * (capacite - disponibles) / capacite; }

    /** Des usagers empruntent ou restituent un véhicule au hasard. */
    @Override
    public void simulerEvolution(Random rnd) {
        try {
            if (rnd.nextBoolean()) emprunter(); else restituer();
        } catch (IllegalStateException e) {
            // station vide, pleine ou hors service : rien ne se passe pendant ce pas
        }
    }
}
