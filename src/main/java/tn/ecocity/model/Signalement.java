package tn.ecocity.model;

import java.time.LocalDate;

/** Signalement d'un problème (équipement endommagé, dépôt sauvage...) par un citoyen. */
public class Signalement {
    private static int compteur = 0;

    private final int id;
    private final String titre;
    private final String description;
    private final EquipementUrbain equipement; // peut être null (problème général)
    private final Citoyen auteur;
    private final LocalDate dateCreation;
    private StatutSignalement statut;
    private AgentMunicipal agent;

    public Signalement(String titre, String description, EquipementUrbain equipement, Citoyen auteur) {
        if (titre == null || titre.isBlank()) throw new IllegalArgumentException("Le titre est obligatoire");
        if (auteur == null) throw new IllegalArgumentException("L'auteur est obligatoire");
        this.id = ++compteur;
        this.titre = titre.trim();
        this.description = description == null ? "" : description.trim();
        this.equipement = equipement;
        this.auteur = auteur;
        this.dateCreation = LocalDate.now();
        this.statut = StatutSignalement.OUVERT;
    }

    public void prendreEnCharge(AgentMunicipal agent) {
        if (statut != StatutSignalement.OUVERT) throw new IllegalStateException("Signalement déjà pris en charge");
        this.agent = agent;
        this.statut = StatutSignalement.EN_COURS;
    }

    /** Résout le signalement et déclenche la maintenance de l'équipement concerné, s'il y en a un. */
    public void resoudre() {
        if (statut != StatutSignalement.EN_COURS) throw new IllegalStateException("Le signalement n'est pas en cours");
        if (equipement != null) equipement.effectuerMaintenance();
        agent.incrementerInterventions();
        statut = StatutSignalement.RESOLU;
    }

    public int getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public EquipementUrbain getEquipement() { return equipement; }
    public Citoyen getAuteur() { return auteur; }
    public LocalDate getDateCreation() { return dateCreation; }
    public StatutSignalement getStatut() { return statut; }
    public AgentMunicipal getAgent() { return agent; }
}
