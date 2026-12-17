import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Carte {
    private final int tailleCases;
    private final int nbColonnes;
    private final int nbLignes;
    private final List<Case> cases;

    public Carte(int nbLignes, int nbColonnes, int tailleCases) {
        if (nbLignes <= 0 || nbColonnes <= 0 || tailleCases <= 0) {
            throw new IllegalArgumentException("Dimensions et taille des cases doivent être positives.");
        }
        this.nbLignes = nbLignes;
        this.nbColonnes = nbColonnes;
        this.tailleCases = tailleCases;
        this.cases = new ArrayList<>(Collections.nCopies(nbLignes * nbColonnes, null));
    }

    public int getTailleCases() {
        return tailleCases;
    }

    public int getNbLignes() {
        return nbLignes;
    }

    public int getNbColonnes() {
        return nbColonnes;
    }

    public Case getCase(int ligne, int colonne) {
        if (!coordonneesValides(ligne, colonne)) {
            throw new IllegalArgumentException("La case est hors de la carte.");
        }
        Case c = cases.get(ligne * nbColonnes + colonne);
        if (c == null) {
            throw new IllegalStateException("La case n'a pas encore été initialisée.");
        }
        return c;
    }

    public void setCase(int ligne, int colonne, Case c) {
        if (!coordonneesValides(ligne, colonne) || c == null
                || c.getLigne() != ligne || c.getColonne() != colonne) {
            throw new IllegalArgumentException("La case doit correspondre aux coordonnées indiquées.");
        }
        cases.set(ligne * nbColonnes + colonne, c);
    }

    public boolean caseExiste(Case src) {
        return src != null && coordonneesValides(src.getLigne(), src.getColonne());
    }

    public boolean voisinExiste(Case src, Direction dir) {
        if (!caseExiste(src) || dir == null) {
            return false;
        }
        switch (dir) {
            case NORD:
                return src.getLigne() > 0;
            case SUD:
                return src.getLigne() + 1 < nbLignes;
            case EST:
                return src.getColonne() + 1 < nbColonnes;
            case OUEST:
                return src.getColonne() > 0;
            default:
                return false;
        }
    }

    public Case getVoisin(Case src, Direction dir) {
        if (!voisinExiste(src, dir)) {
            throw new IllegalArgumentException("Le voisin n'existe pas.");
        }
        switch (dir) {
            case NORD:
                return getCase(src.getLigne() - 1, src.getColonne());
            case SUD:
                return getCase(src.getLigne() + 1, src.getColonne());
            case EST:
                return getCase(src.getLigne(), src.getColonne() + 1);
            case OUEST:
                return getCase(src.getLigne(), src.getColonne() - 1);
            default:
                throw new IllegalArgumentException("Direction inconnue.");
        }
    }

    private boolean coordonneesValides(int ligne, int colonne) {
        return ligne >= 0 && ligne < nbLignes && colonne >= 0 && colonne < nbColonnes;
    }
}
