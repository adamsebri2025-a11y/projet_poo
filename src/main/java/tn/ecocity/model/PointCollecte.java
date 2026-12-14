package tn.ecocity.model;

import java.util.Random;

/** Niveau 2 : équipement de collecte de déchets avec une capacité en litres. */
public abstract class PointCollecte extends EquipementUrbain {
    private final int capaciteLitres;
    private int niveauLitres;

    protected PointCollecte(String prefixe, String nom, String quartier, double lat, double lon, int capaciteLitres) {
        super(prefixe, nom, quartier, lat, lon);
        if (capaciteLitres <= 0) throw new IllegalArgumentException("La capacité doit être positive");
        this.capaciteLitres = capaciteLitres;
    }

    public int getCapaciteLitres() { return capaciteLitres; }
    public int getNiveauLitres() { return niveauLitres; }

    public void deposer(int litres) {
        if (litres <= 0) throw new IllegalArgumentException("Volume invalide");
        if (niveauLitres + litres > capaciteLitres) throw new IllegalStateException("Capacité dépassée");
        niveauLitres += litres;
    }

    public void vider() { niveauLitres = 0; }

    @Override
    public double getTauxUtilisation() { return 100.0 * niveauLitres / capaciteLitres; }

    /** Des déchets sont déposés au hasard ; le dépôt passe par deposer() (redéfinie dans ConteneurRecyclage). */
    @Override
    public void simulerEvolution(Random rnd) {
        int litres = Math.min(1 + rnd.nextInt(12), capaciteLitres - niveauLitres);
        if (litres > 0) deposer(litres);
    }

    /** Une collecte est nécessaire à partir de 80 % de remplissage. */
    @Override
    public boolean necessiteMaintenance() { return getTauxUtilisation() >= 80; }

    @Override
    public void effectuerMaintenance() { vider(); }
}
