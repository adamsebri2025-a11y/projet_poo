package tn.ecocity.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Classe mère abstraite des utilisateurs. Le mot de passe est stocké haché (SHA-256). */
public abstract class Utilisateur {
    private static int compteur = 0;

    private final int id;
    private String nom;
    private final String email;
    private final String motDePasseHache;

    protected Utilisateur(String nom, String email, String motDePasse) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire");
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Adresse e-mail invalide");
        }
        if (motDePasse == null || motDePasse.length() < 4) {
            throw new IllegalArgumentException("Mot de passe trop court (4 caractères minimum)");
        }
        this.id = ++compteur;
        this.nom = nom.trim();
        this.email = email.trim().toLowerCase();
        this.motDePasseHache = hacher(motDePasse);
    }

    private static String hacher(String texte) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(texte.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public boolean verifierMotDePasse(String motDePasse) {
        return motDePasse != null && motDePasseHache.equals(hacher(motDePasse));
    }

    /** Libellé du rôle (polymorphisme). */
    public abstract String getRole();

    /** Droit de maintenance des équipements et de traitement des signalements. */
    public abstract boolean peutGererEquipements();

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire");
        this.nom = nom.trim();
    }

    @Override
    public String toString() { return nom + " (" + getRole() + ")"; }
}
