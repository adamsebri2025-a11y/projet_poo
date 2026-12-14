package tn.ecocity.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import tn.ecocity.model.EquipementUrbain;

/** Simule la vie de la ville : à chaque pas, chaque équipement évolue (polymorphisme sur simulerEvolution). */
public class Simulateur {
    private final Random rnd = new Random();
    private int pas;

    /** Avance d'un pas et renvoie les alertes apparues pendant ce pas. */
    public List<String> avancer(List<EquipementUrbain> equipements) {
        pas++;
        List<String> alertes = new ArrayList<>();
        for (EquipementUrbain e : equipements) {
            boolean avant = e.necessiteMaintenance();
            e.simulerEvolution(rnd);
            if (!avant && e.necessiteMaintenance()) {
                alertes.add("⚠ " + e.getNom() + " nécessite une intervention (" + e.getDetails() + ")");
            }
        }
        return alertes;
    }

    public int getPas() { return pas; }
}
