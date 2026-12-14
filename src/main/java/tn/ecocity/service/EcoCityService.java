package tn.ecocity.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import tn.ecocity.model.*;

/** Couche métier centrale (singleton) : stocke les données en mémoire et expose les traitements. */
public class EcoCityService {
    private static EcoCityService instance;

    private final List<EquipementUrbain> equipements = new ArrayList<>();
    private final List<Utilisateur> utilisateurs = new ArrayList<>();
    private final List<Signalement> signalements = new ArrayList<>();
    private final List<Position> lieuxReference = new ArrayList<>();
    private final Position depot = new Position("Dépôt municipal", 36.8065, 10.1700);
    private final Simulateur simulateur = new Simulateur();
    private final PlanificateurTournee planificateur = new PlanificateurTournee();

    private EcoCityService() {
        DonneesDemo.charger(this);
    }

    public static synchronized EcoCityService getInstance() {
        if (instance == null) instance = new EcoCityService();
        return instance;
    }

    // ---------- Utilisateurs ----------
    public Optional<Utilisateur> authentifier(String email, String motDePasse) {
        if (email == null) return Optional.empty();
        String e = email.trim().toLowerCase();
        return utilisateurs.stream()
                .filter(u -> u.getEmail().equals(e) && u.verifierMotDePasse(motDePasse))
                .findFirst();
    }

    public Citoyen inscrireCitoyen(String nom, String email, String motDePasse) {
        Citoyen c = new Citoyen(nom, email, motDePasse); // valide les champs
        if (utilisateurs.stream().anyMatch(u -> u.getEmail().equals(c.getEmail()))) {
            throw new IllegalArgumentException("Cette adresse e-mail est déjà utilisée");
        }
        utilisateurs.add(c);
        return c;
    }

    void ajouterUtilisateur(Utilisateur u) { utilisateurs.add(u); }

    public List<Citoyen> getCitoyens() {
        List<Citoyen> res = new ArrayList<>();
        for (Utilisateur u : utilisateurs) if (u instanceof Citoyen c) res.add(c);
        return res;
    }

    public List<Citoyen> getClassement() {
        List<Citoyen> res = getCitoyens();
        res.sort(Comparator.comparingInt(Citoyen::getPoints).reversed());
        return res;
    }

    // ---------- Équipements ----------
    void ajouterEquipement(EquipementUrbain e) { equipements.add(e); }
    void ajouterLieu(Position p) { lieuxReference.add(p); }

    public List<EquipementUrbain> getEquipements() { return equipements; }
    public List<Position> getLieuxReference() { return lieuxReference; }

    public List<String> getTypesEquipements() {
        return equipements.stream().map(EquipementUrbain::getType).distinct().sorted().toList();
    }

    public List<EquipementUrbain> getEquipementsAMaintenir() {
        // On manipule les équipements à travers l'interface Maintenable.
        List<EquipementUrbain> res = new ArrayList<>();
        for (EquipementUrbain e : equipements) {
            Maintenable m = e;
            if (m.necessiteMaintenance()) res.add(e);
        }
        return res;
    }

    /** Effectue la maintenance de tous les équipements concernés ; renvoie leur nombre. */
    public int maintenirTout(AgentMunicipal agent) {
        List<EquipementUrbain> liste = getEquipementsAMaintenir();
        for (Maintenable m : liste) {
            m.effectuerMaintenance();
            agent.incrementerInterventions();
        }
        return liste.size();
    }

    /** Équipement en service le plus proche d'une position (filtre optionnel sur le type). */
    public Optional<EquipementUrbain> equipementLePlusProche(Localisable position, String type) {
        return equipements.stream()
                .filter(EquipementUrbain::isEnService)
                .filter(e -> type == null || e.getType().equals(type))
                .min(Comparator.comparingDouble(e -> e.distanceVers(position)));
    }

    // ---------- Simulation et tournées ----------
    public Position getDepot() { return depot; }

    /** Avance la simulation d'un pas et renvoie les alertes générées. */
    public List<String> avancerSimulation() { return simulateur.avancer(equipements); }

    /** Tournée optimisée passant par tous les équipements qui nécessitent une intervention. */
    public Tournee planifierTournee() {
        return planificateur.planifier(depot, getEquipementsAMaintenir());
    }

    /** L'agent effectue la maintenance de chaque étape ; renvoie le nombre d'interventions. */
    public int executerTournee(Tournee tournee, AgentMunicipal agent) {
        int n = 0;
        for (Maintenable m : tournee.getEtapes()) {
            m.effectuerMaintenance();
            agent.incrementerInterventions();
            n++;
        }
        return n;
    }

    // ---------- Signalements ----------
    public Signalement creerSignalement(String titre, String description, EquipementUrbain eq, Citoyen auteur) {
        Signalement s = new Signalement(titre, description, eq, auteur);
        signalements.add(s);
        return s;
    }

    public List<Signalement> getSignalements() { return signalements; }

    public List<Signalement> getSignalementsDe(Citoyen c) {
        return signalements.stream().filter(s -> s.getAuteur() == c).toList();
    }

    public long compterSignalements(StatutSignalement statut) {
        return signalements.stream().filter(s -> s.getStatut() == statut).count();
    }

    // ---------- Statistiques ----------
    public double getCO2TotalVille() {
        return getCitoyens().stream().mapToDouble(Citoyen::getCO2Total).sum();
    }

    public long getNombreActions() {
        return getCitoyens().stream().mapToLong(c -> c.getActions().size()).sum();
    }

    /** Taux d'utilisation moyen par type d'équipement. */
    public Map<String, Double> getUtilisationMoyenneParType() {
        Map<String, Double> res = new LinkedHashMap<>();
        for (String type : getTypesEquipements()) {
            res.put(type, equipements.stream()
                    .filter(e -> e.getType().equals(type))
                    .mapToDouble(EquipementUrbain::getTauxUtilisation)
                    .average().orElse(0));
        }
        return res;
    }
}
