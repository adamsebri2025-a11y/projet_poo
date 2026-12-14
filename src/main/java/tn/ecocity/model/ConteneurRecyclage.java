package tn.ecocity.model;

/** Niveau 3 : conteneur de tri sélectif qui suit le poids collecté. */
public class ConteneurRecyclage extends PointCollecte {
    private static final double KG_PAR_LITRE = 0.1;
    private final TypeDechet typeDechet;
    private double poidsKg;

    public ConteneurRecyclage(String nom, String quartier, double lat, double lon,
                              int capaciteLitres, TypeDechet typeDechet) {
        super("CR", nom, quartier, lat, lon, capaciteLitres);
        this.typeDechet = typeDechet;
    }

    public TypeDechet getTypeDechet() { return typeDechet; }
    public double getPoidsKg() { return poidsKg; }

    @Override
    public void deposer(int litres) {
        super.deposer(litres);
        poidsKg += litres * KG_PAR_LITRE;
    }

    @Override
    public void vider() {
        super.vider();
        poidsKg = 0;
    }

    @Override public String getType() { return "Conteneur de recyclage"; }

    @Override
    public String getDetails() {
        return typeDechet + " – " + String.format("%.1f", poidsKg) + " kg collectés";
    }
}
