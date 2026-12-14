package tn.ecocity.model;

/** Contrat : toute action dont l'impact écologique peut être mesuré. */
public interface Mesurable {
    /** CO2 évité, en kilogrammes. */
    double calculerCO2Economise();

    /** Points de fidélité éco-citoyens gagnés. */
    int calculerPoints();

    default String getResumeImpact() {
        return String.format("%.2f kg CO₂ évités, %d points", calculerCO2Economise(), calculerPoints());
    }
}
