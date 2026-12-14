package tn.ecocity.model;

import java.time.LocalDate;

/** Action éco-citoyenne : classe abstraite qui implémente le contrat Mesurable. */
public abstract class ActionEcologique implements Mesurable {
    private final LocalDate date;
    private final String description;

    protected ActionEcologique(String description) {
        this.date = LocalDate.now();
        this.description = (description == null || description.isBlank()) ? "—" : description.trim();
    }

    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }

    public abstract String getType();

    /** Quantité saisie, avec son unité (ex : "2.5 kg"). */
    public abstract String getQuantite();

    @Override
    public String toString() { return getType() + " – " + getQuantite(); }
}
