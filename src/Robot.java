import java.util.List;

public abstract class Robot {
    private Case position;
    private long dateDisponible;
    private int nbLitresRobot;
    private final int tailleReservoir;
    private final int volumeIntervention;
    private final double vitesseBase;
    private StrategieChemin strategieChemin = new Dijkstra();

    protected Robot(Case position, int volumeIntervention, int tailleReservoir, double vitesseBase) {
        if (position == null || volumeIntervention <= 0 || tailleReservoir == 0 || tailleReservoir < -1
                || !Double.isFinite(vitesseBase) || vitesseBase <= 0) {
            throw new IllegalArgumentException("Paramètres du robot invalides.");
        }
        this.position = position;
        this.volumeIntervention = volumeIntervention;
        this.tailleReservoir = tailleReservoir;
        this.nbLitresRobot = tailleReservoir;
        this.vitesseBase = vitesseBase;
    }

    public Case getPosition() {
        return position;
    }

    public void setPosition(Case position) {
        if (position == null) {
            throw new IllegalArgumentException("La position du robot est obligatoire.");
        }
        this.position = position;
    }

    public int getVolumeIntervention() {
        return volumeIntervention;
    }

    public int getNbLitresRobot() {
        return nbLitresRobot;
    }

    public void setNbLitresRobot(int nbLitresRobot) {
        if (tailleReservoir < 0) {
            this.nbLitresRobot = -1;
        } else if (nbLitresRobot < 0 || nbLitresRobot > tailleReservoir) {
            throw new IllegalArgumentException("Le volume d'eau doit être compris entre 0 et la capacité.");
        } else {
            this.nbLitresRobot = nbLitresRobot;
        }
    }

    public int getTailleReservoir() {
        return tailleReservoir;
    }

    protected double getVitesseBase() {
        return vitesseBase;
    }

    public long getDateDisponible() {
        return dateDisponible;
    }

    public void setDateDisponible(long dateDisponible) {
        this.dateDisponible = Math.max(this.dateDisponible, dateDisponible);
    }

    public boolean estDisponible(long date) {
        return date >= dateDisponible;
    }

    public void setStrategieChemin(StrategieChemin strategieChemin) {
        if (strategieChemin == null) {
            throw new IllegalArgumentException("La stratégie de chemin est obligatoire.");
        }
        this.strategieChemin = strategieChemin;
    }

    public boolean aDeLEau() {
        return tailleReservoir < 0 || nbLitresRobot > 0;
    }

    protected boolean estAProximiteDeLEau(Carte carte) {
        if (carte == null || !carte.caseExiste(position)) {
            return false;
        }
        for (Direction direction : Direction.values()) {
            if (carte.voisinExiste(position, direction)
                    && carte.getVoisin(position, direction).getNature() == NatureTerrain.EAU) {
                return true;
            }
        }
        return false;
    }

    public double tempsDeDeplacement(Case arrivee, int tailleCases) {
        return tempsDeDeplacement(position, arrivee, tailleCases);
    }

    public double tempsDeDeplacement(Case depart, Case arrivee, int tailleCases) {
        if (depart == null || arrivee == null || tailleCases <= 0) {
            throw new IllegalArgumentException("Les cases et la taille doivent être valides.");
        }
        double vitesseMoyenne = (getVitesse(depart.getNature()) + getVitesse(arrivee.getNature())) / 2.0;
        return (tailleCases / 1000.0) / vitesseMoyenne * 3600.0;
    }

    public double tempsPourAllerVers(Case destination, Carte carte) {
        return strategieChemin.tempsChemin(this, destination, carte);
    }

    public List<Case> cheminVers(Case destination, Carte carte) {
        return strategieChemin.plusCourtChemin(this, destination, carte);
    }

    public void allerVers(Case destination, Carte carte, Simulateur simulateur, DonneesSimulation donnees) {
        List<Case> chemin = strategieChemin.plusCourtChemin(this, destination, carte);
        long date = Math.max(simulateur.getDateCourante(), dateDisponible);
        Case depart = position;
        for (Case etape : chemin) {
            long duree = Math.max(1L,
                    Math.round(tempsDeDeplacement(depart, etape, carte.getTailleCases())));
            simulateur.ajouteEvenement(new Deplacement(date, this, etape, donnees));
            date += duree;
            depart = etape;
        }
    }

    public abstract double getVitesse(NatureTerrain nature);
    public abstract int deverserEau();
    public abstract void remplirReservoir();
    public abstract boolean autorisationDeplacement(NatureTerrain nature);
    public abstract boolean peutSeRemplir(Carte carte);
    public abstract long dureeDeversement();
    public abstract long dureeRemplissage();
}
