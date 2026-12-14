package tn.ecocity.model;

public enum StatutSignalement {
    OUVERT("Ouvert"), EN_COURS("En cours"), RESOLU("Résolu");

    private final String libelle;

    StatutSignalement(String libelle) { this.libelle = libelle; }

    @Override
    public String toString() { return libelle; }
}
