package tn.ecocity.model;

/** Types de déchets avec un facteur indicatif de CO2 évité par kg recyclé. */
public enum TypeDechet {
    PLASTIQUE("Plastique", 1.5),
    VERRE("Verre", 0.3),
    PAPIER("Papier / carton", 0.9),
    METAL("Métal", 4.0),
    ORGANIQUE("Organique", 0.5);

    private final String libelle;
    private final double facteurCO2;

    TypeDechet(String libelle, double facteurCO2) {
        this.libelle = libelle;
        this.facteurCO2 = facteurCO2;
    }

    public String getLibelle() { return libelle; }
    public double getFacteurCO2() { return facteurCO2; }

    @Override
    public String toString() { return libelle; }
}
