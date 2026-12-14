package tn.ecocity.model;

public class AgentMunicipal extends Utilisateur {
    private final String service;
    private int interventions;

    public AgentMunicipal(String nom, String email, String motDePasse, String service) {
        super(nom, email, motDePasse);
        this.service = service;
    }

    public String getService() { return service; }
    public int getInterventions() { return interventions; }
    public void incrementerInterventions() { interventions++; }

    @Override public String getRole() { return "Agent municipal (" + service + ")"; }
    @Override public boolean peutGererEquipements() { return true; }
}
