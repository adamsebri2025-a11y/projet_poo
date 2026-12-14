package tn.ecocity.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import tn.ecocity.model.EquipementUrbain;
import tn.ecocity.model.Localisable;

/**
 * Calcule la tournée de maintenance la plus courte possible :
 * 1) heuristique du plus proche voisin, 2) amélioration locale par l'algorithme 2-opt.
 */
public class PlanificateurTournee {

    public Tournee planifier(Localisable depot, List<EquipementUrbain> aVisiter) {
        double naive = longueur(depot, aVisiter);
        List<EquipementUrbain> route = plusProcheVoisin(depot, aVisiter);
        route = deuxOpt(depot, route);
        return new Tournee(depot, route, longueur(depot, route), naive);
    }

    private List<EquipementUrbain> plusProcheVoisin(Localisable depot, List<EquipementUrbain> aVisiter) {
        List<EquipementUrbain> restants = new ArrayList<>(aVisiter);
        List<EquipementUrbain> route = new ArrayList<>();
        Localisable courant = depot;
        while (!restants.isEmpty()) {
            EquipementUrbain meilleur = restants.get(0);
            for (EquipementUrbain e : restants) {
                if (e.distanceVers(courant) < meilleur.distanceVers(courant)) meilleur = e;
            }
            route.add(meilleur);
            restants.remove(meilleur);
            courant = meilleur;
        }
        return route;
    }

    private List<EquipementUrbain> deuxOpt(Localisable depot, List<EquipementUrbain> route) {
        List<EquipementUrbain> best = new ArrayList<>(route);
        boolean ameliore = true;
        while (ameliore) {
            ameliore = false;
            for (int i = 0; i < best.size() - 1; i++) {
                for (int j = i + 1; j < best.size(); j++) {
                    List<EquipementUrbain> candidat = new ArrayList<>(best);
                    Collections.reverse(candidat.subList(i, j + 1));
                    if (longueur(depot, candidat) < longueur(depot, best) - 1e-9) {
                        best = candidat;
                        ameliore = true;
                    }
                }
            }
        }
        return best;
    }

    /** Longueur du circuit dépôt → étapes → dépôt, en km. */
    public double longueur(Localisable depot, List<EquipementUrbain> etapes) {
        if (etapes.isEmpty()) return 0;
        double total = depot.distanceVers(etapes.get(0));
        for (int i = 0; i < etapes.size() - 1; i++) total += etapes.get(i).distanceVers(etapes.get(i + 1));
        return total + etapes.get(etapes.size() - 1).distanceVers(depot);
    }
}
