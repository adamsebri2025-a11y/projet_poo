package tn.ecocity.model;

/** Contrat : tout équipement pouvant nécessiter une intervention technique. */
public interface Maintenable {
    boolean necessiteMaintenance();

    void effectuerMaintenance();

    default String getEtatMaintenance() {
        return necessiteMaintenance() ? "À maintenir" : "OK";
    }
}
