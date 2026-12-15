package tn.ecocity.export;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Générateur de PDF minimal, sans bibliothèque externe : texte (Helvetica), colonnes, traits et pagination A4.
 */
public class PdfSimple {
    private static final float LARGEUR = 595, HAUTEUR = 842, MARGE = 50;
    private static final Charset WIN = Charset.forName("windows-1252");

    private static class Element {
        float taille;
        boolean gras;
        boolean trait;
        float espace;
        String[] cellules;
        float[] colonnes;
    }

    private final List<Element> elements = new ArrayList<>();
    private float[] colonnes = { MARGE };

    /** Positions horizontales (en points) des colonnes pour les lignes suivantes. */
    public void colonnes(float... positions) { this.colonnes = positions; }

    /** Ajoute une ligne de texte ; chaque cellule va dans la colonne correspondante. */
    public void texte(float taille, boolean gras, String... cellules) {
        Element e = new Element();
        e.taille = taille;
        e.gras = gras;
        e.cellules = cellules;
        e.colonnes = colonnes;
        elements.add(e);
    }

    public void trait() {
        Element e = new Element();
        e.trait = true;
        elements.add(e);
    }

    public void espace(float hauteur) {
        Element e = new Element();
        e.espace = hauteur;
        elements.add(e);
    }

    public void enregistrer(Path fichier) throws IOException {
        List<StringBuilder> pages = new ArrayList<>();
        StringBuilder page = new StringBuilder();
        float y = HAUTEUR - MARGE;
        for (Element e : elements) {
            float h = e.trait ? 8 : e.espace > 0 ? e.espace : e.taille * 1.6f;
            if (y - h < MARGE + 15) {
                pages.add(page);
                page = new StringBuilder();
                y = HAUTEUR - MARGE;
            }
            y -= h;
            if (e.trait) {
                page.append(String.format(Locale.US, "0.6 G 0.6 w %.1f %.1f m %.1f %.1f l S 0 G\n",
                        MARGE, y + 3, LARGEUR - MARGE, y + 3));
            } else if (e.cellules != null) {
                for (int i = 0; i < e.cellules.length; i++) {
                    float x = e.colonnes[Math.min(i, e.colonnes.length - 1)];
                    float suivant = i + 1 < e.colonnes.length && i + 1 < e.cellules.length ? e.colonnes[i + 1] : LARGEUR - MARGE;
                    int maxCar = Math.max(1, (int) ((suivant - x - 4) / (e.taille * 0.52f)));
                    String t = e.cellules[i] == null ? "" : e.cellules[i];
                    if (t.length() > maxCar) t = t.substring(0, Math.max(1, maxCar - 1)) + ".";
                    page.append(String.format(Locale.US, "BT /F%d %.1f Tf %.1f %.1f Td (%s) Tj ET\n",
                            e.gras ? 2 : 1, e.taille, x, y, echapper(t)));
                }
            }
        }
        pages.add(page);

        int n = pages.size();
        for (int i = 0; i < n; i++) {
            pages.get(i).append(String.format(Locale.US, "BT /F1 9 Tf %.1f 30 Td (Page %d / %d) Tj ET\n",
                    LARGEUR / 2 - 25, i + 1, n));
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        ecrire(out, "%PDF-1.4\n");
        objet(out, offsets, "<< /Type /Catalog /Pages 2 0 R >>");
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) kids.append(5 + 2 * i).append(" 0 R ");
        objet(out, offsets, "<< /Type /Pages /Kids [ " + kids + "] /Count " + n + " >>");
        objet(out, offsets, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
        objet(out, offsets, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");
        for (int i = 0; i < n; i++) {
            objet(out, offsets, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + (int) LARGEUR + " " + (int) HAUTEUR
                    + "] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + (6 + 2 * i) + " 0 R >>");
            byte[] flux = pages.get(i).toString().getBytes(WIN);
            offsets.add(out.size());
            ecrire(out, (offsets.size()) + " 0 obj\n<< /Length " + flux.length + " >>\nstream\n");
            out.write(flux);
            ecrire(out, "endstream\nendobj\n");
        }
        int debutXref = out.size();
        ecrire(out, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int off : offsets) ecrire(out, String.format(Locale.US, "%010d 00000 n \n", off));
        ecrire(out, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + debutXref + "\n%%EOF\n");
        Files.write(fichier, out.toByteArray());
    }

    private void objet(ByteArrayOutputStream out, List<Integer> offsets, String contenu) throws IOException {
        offsets.add(out.size());
        ecrire(out, offsets.size() + " 0 obj\n" + contenu + "\nendobj\n");
    }

    private void ecrire(ByteArrayOutputStream out, String s) throws IOException { out.write(s.getBytes(WIN)); }

    /** Échappe les caractères spéciaux PDF et remplace les caractères non supportés par « ? ». */
    private String echapper(String texte) {
        CharsetEncoder enc = WIN.newEncoder();
        StringBuilder sb = new StringBuilder();
        for (char c : texte.toCharArray()) {
            if (c < 32) continue;
            if (c == '(' || c == ')' || c == '\\') sb.append('\\').append(c);
            else sb.append(enc.canEncode(c) ? c : '?');
        }
        return sb.toString();
    }
}
