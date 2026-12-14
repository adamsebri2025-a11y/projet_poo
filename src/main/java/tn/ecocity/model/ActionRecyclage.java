package tn.ecocity.model;

public class ActionRecyclage extends ActionEcologique {
    private final TypeDechet typeDechet;
    private final double poidsKg;

    public ActionRecyclage(TypeDechet typeDechet, double poidsKg, String description) {
        super(description);
        if (typeDechet == null) throw new IllegalArgumentException("Type de déchet obligatoire");
        if (poidsKg <= 0) throw new IllegalArgumentException("Le poids doit être positif");
        this.typeDechet = typeDechet;
        this.poidsKg = poidsKg;
    }

    public TypeDechet getTypeDechet() { return typeDechet; }
    public double getPoidsKg() { return poidsKg; }

    @Override public String getType() { return "Recyclage (" + typeDechet + ")"; }
    @Override public String getQuantite() { return String.format("%.1f kg", poidsKg); }
    @Override public double calculerCO2Economise() { return poidsKg * typeDechet.getFacteurCO2(); }
    @Override public int calculerPoints() { return (int) Math.round(poidsKg * 10); }
}
