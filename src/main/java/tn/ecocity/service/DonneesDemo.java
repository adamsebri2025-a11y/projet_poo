package tn.ecocity.service;

import tn.ecocity.model.*;

/** Jeu de données de démonstration (Grand Tunis). */
final class DonneesDemo {
    private DonneesDemo() { }

    static void charger(EcoCityService s) {
        s.ajouterLieu(new Position("Tunis Centre-ville", 36.8008, 10.1800));
        s.ajouterLieu(new Position("Lac 1", 36.8320, 10.2380));
        s.ajouterLieu(new Position("El Menzah", 36.8420, 10.1650));
        s.ajouterLieu(new Position("Le Bardo", 36.8090, 10.1340));
        s.ajouterLieu(new Position("Carthage", 36.8528, 10.3233));
        s.ajouterLieu(new Position("La Marsa", 36.8782, 10.3247));

        // Poubelles intelligentes
        PoubelleIntelligente p1 = new PoubelleIntelligente("Poubelle Avenue Bourguiba", "Centre-ville", 36.7995, 10.1815, 240, TypeDechet.PLASTIQUE);
        p1.deposer(210);
        PoubelleIntelligente p2 = new PoubelleIntelligente("Poubelle Lac 1 Promenade", "Lac 1", 36.8330, 10.2370, 240, TypeDechet.ORGANIQUE);
        p2.deposer(60);
        PoubelleIntelligente p3 = new PoubelleIntelligente("Poubelle El Menzah 6", "El Menzah", 36.8430, 10.1640, 120, TypeDechet.PAPIER);
        p3.deposer(40);
        p3.setBatteriePourcent(12);
        s.ajouterEquipement(p1);
        s.ajouterEquipement(p2);
        s.ajouterEquipement(p3);

        // Conteneurs de recyclage
        ConteneurRecyclage c1 = new ConteneurRecyclage("Conteneur Verre Bardo", "Le Bardo", 36.8085, 10.1350, 500, TypeDechet.VERRE);
        c1.deposer(150);
        ConteneurRecyclage c2 = new ConteneurRecyclage("Conteneur Papier Carthage", "Carthage", 36.8520, 10.3230, 500, TypeDechet.PAPIER);
        c2.deposer(430);
        ConteneurRecyclage c3 = new ConteneurRecyclage("Conteneur Métal La Marsa", "La Marsa", 36.8780, 10.3250, 300, TypeDechet.METAL);
        c3.deposer(90);
        s.ajouterEquipement(c1);
        s.ajouterEquipement(c2);
        s.ajouterEquipement(c3);

        // Stations de vélos
        StationVelo v1 = new StationVelo("Station Vélo République", "Centre-ville", 36.8010, 10.1790, 20, 12);
        StationVelo v2 = new StationVelo("Station Vélo Lac 2", "Lac 1", 36.8350, 10.2400, 16, 5);
        v2.signalerPanne();
        v2.signalerPanne();
        StationVelo v3 = new StationVelo("Station Vélo Menzah 9", "El Menzah", 36.8410, 10.1680, 12, 10);
        s.ajouterEquipement(v1);
        s.ajouterEquipement(v2);
        s.ajouterEquipement(v3);

        // Bornes de recharge
        BorneRecharge b1 = new BorneRecharge("Borne Tunis City", "Centre-ville", 36.8030, 10.1760, 4, 2, 22);
        BorneRecharge b2 = new BorneRecharge("Borne Carthage Salammbô", "Carthage", 36.8540, 10.3180, 2, 0, 50);
        BorneRecharge b3 = new BorneRecharge("Borne La Marsa Corniche", "La Marsa", 36.8770, 10.3270, 2, 2, 22);
        b3.setEnService(false);
        s.ajouterEquipement(b1);
        s.ajouterEquipement(b2);
        s.ajouterEquipement(b3);

        // Utilisateurs
        AgentMunicipal agent = new AgentMunicipal("Karim Trabelsi", "agent@ecocity.tn", "admin", "Propreté urbaine");
        Citoyen amine = new Citoyen("Amine Ben Salah", "amine@ecocity.tn", "1234");
        Citoyen sarra = new Citoyen("Sarra Gharbi", "sarra@ecocity.tn", "1234");
        Citoyen yassine = new Citoyen("Yassine Mejri", "yassine@ecocity.tn", "1234");
        s.ajouterUtilisateur(agent);
        s.ajouterUtilisateur(amine);
        s.ajouterUtilisateur(sarra);
        s.ajouterUtilisateur(yassine);

        amine.enregistrerAction(new ActionRecyclage(TypeDechet.PLASTIQUE, 4.5, "Bouteilles du mois"));
        amine.enregistrerAction(new TrajetVelo(12, "Domicile → travail"));
        sarra.enregistrerAction(new Covoiturage(35, 3, "Trajet vers Hammamet"));
        sarra.enregistrerAction(new ActionRecyclage(TypeDechet.VERRE, 8, "Bocaux"));
        sarra.enregistrerAction(new TrajetVelo(30, "Sortie du week-end"));
        yassine.enregistrerAction(new ActionRecyclage(TypeDechet.METAL, 2, "Canettes"));

        s.creerSignalement("Capteur défectueux", "La poubelle ne remonte plus son niveau.", p3, amine);
        s.creerSignalement("Conteneur plein", "Le conteneur déborde depuis deux jours.", c2, sarra);
    }
}
