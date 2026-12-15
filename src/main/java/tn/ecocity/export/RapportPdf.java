package tn.ecocity.export;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import tn.ecocity.model.Citoyen;
import tn.ecocity.model.EquipementUrbain;
import tn.ecocity.model.Signalement;
import tn.ecocity.model.StatutSignalement;
import tn.ecocity.model.Utilisateur;
import tn.ecocity.service.EcoCityService;

/** Construit le rapport PDF de la ville durable à partir des données du service. */
public final class RapportPdf {
    private RapportPdf() { }

    public static void generer(EcoCityService service, Utilisateur auteur, Path fichier) throws IOException {
        PdfSimple pdf = new PdfSimple();
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        pdf.colonnes(50);
        pdf.texte(22, true, "ECOCITY - Rapport de la ville durable");
        pdf.texte(10, false, "Généré le " + date + " par " + auteur.getNom() + " (" + auteur.getRole() + ")");
        pdf.trait();

        // ---- Indicateurs ----
        long enService = service.getEquipements().stream().filter(EquipementUrbain::isEnService).count();
        pdf.espace(8);
        pdf.texte(14, true, "1. Indicateurs clés");
        pdf.texte(11, false, "Équipements en service : " + enService + " / " + service.getEquipements().size());
        pdf.texte(11, false, "Équipements à maintenir : " + service.getEquipementsAMaintenir().size());
        pdf.texte(11, false, String.format("CO2 évité par les citoyens : %.1f kg", service.getCO2TotalVille()));
        pdf.texte(11, false, "Actions éco-citoyennes enregistrées : " + service.getNombreActions());
        pdf.texte(11, false, "Signalements : " + service.compterSignalements(StatutSignalement.OUVERT) + " ouvert(s), "
                + service.compterSignalements(StatutSignalement.EN_COURS) + " en cours, "
                + service.compterSignalements(StatutSignalement.RESOLU) + " résolu(s)");

        // ---- Équipements ----
        pdf.espace(10);
        pdf.texte(14, true, "2. État des équipements");
        pdf.colonnes(50, 105, 213, 348, 410, 455);
        pdf.texte(9, true, "ID", "Type", "Nom", "Quartier", "Util.", "État");
        pdf.trait();
        for (EquipementUrbain e : service.getEquipements()) {
            String etat = e.isEnService() ? e.getEtatMaintenance() : "Hors service";
            pdf.texte(9, false, e.getId(), e.getType(), e.getNom(), e.getQuartier(),
                    String.format("%.0f %%", e.getTauxUtilisation()), etat);
        }

        // ---- Classement ----
        pdf.espace(10);
        pdf.colonnes(50);
        pdf.texte(14, true, "3. Classement éco-citoyen");
        pdf.colonnes(50, 80, 250, 370, 440);
        pdf.texte(9, true, "Rang", "Citoyen", "Niveau", "Points", "CO2 évité (kg)");
        pdf.trait();
        int rang = 1;
        for (Citoyen c : service.getClassement()) {
            pdf.texte(9, false, String.valueOf(rang++), c.getNom(), c.getNiveau(),
                    String.valueOf(c.getPoints()), String.format("%.1f", c.getCO2Total()));
        }

        // ---- Signalements ----
        pdf.espace(10);
        pdf.colonnes(50);
        pdf.texte(14, true, "4. Signalements");
        List<Signalement> signalements = service.getSignalements();
        if (signalements.isEmpty()) {
            pdf.texte(10, false, "Aucun signalement.");
        } else {
            pdf.colonnes(50, 80, 250, 400, 470);
            pdf.texte(9, true, "N°", "Titre", "Équipement", "Statut", "Auteur");
            pdf.trait();
            for (Signalement s : signalements) {
                pdf.texte(9, false, "#" + s.getId(), s.getTitre(),
                        s.getEquipement() == null ? "-" : s.getEquipement().getNom(),
                        s.getStatut().toString(), s.getAuteur().getNom());
            }
        }
        pdf.enregistrer(fichier);
    }
}
