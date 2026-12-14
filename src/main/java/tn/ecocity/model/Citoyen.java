package tn.ecocity.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Citoyen extends Utilisateur {
    private int points;
    private final List<ActionEcologique> actions = new ArrayList<>();

    public Citoyen(String nom, String email, String motDePasse) {
        super(nom, email, motDePasse);
    }

    /** Enregistre l'action : le citoyen reçoit les points calculés (polymorphisme sur Mesurable). */
    public void enregistrerAction(ActionEcologique action) {
        if (action == null) throw new IllegalArgumentException("Action nulle");
        actions.add(action);
        points += action.calculerPoints();
    }

    public int getPoints() { return points; }

    public List<ActionEcologique> getActions() { return Collections.unmodifiableList(actions); }

    public double getCO2Total() {
        double total = 0;
        for (Mesurable m : actions) total += m.calculerCO2Economise();
        return total;
    }

    public double getTotalRecycleKg() {
        double t = 0;
        for (ActionEcologique a : actions) if (a instanceof ActionRecyclage r) t += r.getPoidsKg();
        return t;
    }

    public double getTotalKmVelo() {
        double t = 0;
        for (ActionEcologique a : actions) if (a instanceof TrajetVelo v) t += v.getDistanceKm();
        return t;
    }

    public double getKmCovoiturage() {
        double t = 0;
        for (ActionEcologique a : actions) if (a instanceof Covoiturage c) t += c.getDistanceKm();
        return t;
    }

    /** Badges obtenus (chaque badge connaît sa propre condition). */
    public List<Badge> getBadges() {
        List<Badge> res = new ArrayList<>();
        for (Badge b : Badge.values()) if (b.estObtenuPar(this)) res.add(b);
        return res;
    }

    public String getNiveau() {
        if (points < 100) return "Éco-débutant";
        if (points < 500) return "Éco-engagé";
        return "Éco-champion";
    }

    @Override public String getRole() { return "Citoyen"; }
    @Override public boolean peutGererEquipements() { return false; }
}
