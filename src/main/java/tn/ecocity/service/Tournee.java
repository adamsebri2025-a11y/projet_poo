package tn.ecocity.service;

import java.util.Collections;
import java.util.List;

import tn.ecocity.model.EquipementUrbain;
import tn.ecocity.model.Localisable;

/** Résultat d'une planification : itinéraire d'un agent depuis le dépôt, avec retour au dépôt. */
public class Tournee {
    private final Localisable depot;
    private final List<EquipementUrbain> etapes;
    private final double distanceKm;
    private final double distanceNaiveKm;

    public Tournee(Localisable depot, List<EquipementUrbain> etapes, double distanceKm, double distanceNaiveKm) {
        this.depot = depot;
        this.etapes = etapes;
        this.distanceKm = distanceKm;
        this.distanceNaiveKm = distanceNaiveKm;
    }

    public Localisable getDepot() { return depot; }
    public List<EquipementUrbain> getEtapes() { return Collections.unmodifiableList(etapes); }
    public double getDistanceKm() { return distanceKm; }
    public double getDistanceNaiveKm() { return distanceNaiveKm; }

    /** Pourcentage de distance économisé par rapport à l'ordre de départ. */
    public double getGainPourcent() {
        return distanceNaiveKm == 0 ? 0 : 100.0 * (distanceNaiveKm - distanceKm) / distanceNaiveKm;
    }
}
