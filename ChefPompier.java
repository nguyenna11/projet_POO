import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class ChefPompier {

    public static final long PAS_DECISION_PAR_DEFAUT = 1L;

    protected static final int MAX_VERSEMENTS_PAR_AFFECTATION = 1000;

    private final DonneesSimulation donnees;
    private final Simulateur simulateur;
    private final Carte carte;
    private final long pasDecision;

    private final Map<Robot, Affectation> affectations = new LinkedHashMap<>();
    private final Set<Robot> indisponibles = new HashSet<>();
    private final Map<Robot, List<Case>> pointsDeRechargement = new HashMap<>();
    private final Map<Robot, Case> pointsDEauDuCycle = new HashMap<>();

    private boolean demarre;
    private boolean termine;
    private boolean actionsPlanifiees;

    protected ChefPompier(DonneesSimulation donnees, Simulateur simulateur, long pasDecision) {
        if (donnees == null || simulateur == null) {
            throw new IllegalArgumentException("Les données et le simulateur sont obligatoires.");
        }
        if (pasDecision <= 0) {
            throw new IllegalArgumentException("Le pas de décision doit être strictement positif.");
        }
        this.donnees = donnees;
        this.simulateur = simulateur;
        this.carte = donnees.getCarte();
        this.pasDecision = pasDecision;
    }

    protected ChefPompier(DonneesSimulation donnees, Simulateur simulateur) {
        this(donnees, simulateur, PAS_DECISION_PAR_DEFAUT);
    }

    public final void demarrer() {
        if (demarre) {
            return;
        }
        demarre = true;
        simulateur.ajouteEvenement(
                new EvenementDecision(simulateur.getDateCourante() + pasDecision, this));
    }

    public abstract void planifierActions(long dateCourante);

    private void cycleDeDecision(long dateEvenement) {
        if (termine) {
            return;
        }
        long date = Math.max(dateEvenement, simulateur.getDateCourante());
        pointsDEauDuCycle.clear();
        actionsPlanifiees = false;

        libererAffectationsTerminees(date);
        planifierActions(date);

        if (!resteDesIncendies()) {
            termine = true;
            System.out.println("[ChefPompier] t = " + date + " : tous les incendies sont éteints.");
        } else if (!actionsPlanifiees && !aDesAffectationsEnCours()) {
            termine = true;
            System.out.println("[ChefPompier] t = " + date
                    + " : plus aucune affectation possible, des incendies restent actifs.");
        } else {
            simulateur.ajouteEvenement(new EvenementDecision(date + pasDecision, this));
        }
    }

    public boolean resteDesIncendies() {
        for (Incendie incendie : donnees.getIncendies()) {
            if (!incendie.estEteint()) {
                return true;
            }
        }
        return false;
    }

    public boolean estTermine() {
        return termine;
    }

    public DonneesSimulation getDonnees() {
        return donnees;
    }

    public Carte getCarte() {
        return carte;
    }

    protected final boolean estLibre(Robot robot, long date) {
        return !indisponibles.contains(robot)
                && !affectations.containsKey(robot)
                && robot.estDisponible(date);
    }

    protected final void rendreIndisponible(Robot robot) {
        indisponibles.add(robot);
    }

    protected final void enregistrer(Affectation affectation) {
        if (affectation == null) {
            throw new IllegalArgumentException("L'affectation est obligatoire.");
        }
        affectations.put(affectation.getRobot(), affectation);
        actionsPlanifiees = true;
    }

    private void libererAffectationsTerminees(long date) {
        Iterator<Map.Entry<Robot, Affectation>> iterateur = affectations.entrySet().iterator();
        while (iterateur.hasNext()) {
            Map.Entry<Robot, Affectation> entree = iterateur.next();
            if (entree.getValue().getDateFin() <= date && entree.getKey().estDisponible(date)) {
                iterateur.remove();
            }
        }
    }

    protected final boolean aDesAffectationsEnCours() {
        return !affectations.isEmpty();
    }

    protected final boolean estAffecte(Incendie incendie) {
        for (Affectation affectation : affectations.values()) {
            if (affectation.getIncendie() == incendie) {
                return true;
            }
        }
        return false;
    }

    protected final int besoinRestant(Incendie incendie) {
        long eauEnRoute = 0L;
        for (Affectation affectation : affectations.values()) {
            if (affectation.getIncendie() == incendie) {
                eauEnRoute += affectation.getVolumePlanifie();
            }
        }
        long besoin = (long) incendie.getIntensite() - eauEnRoute;
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, besoin));
    }

    protected final List<Incendie> incendiesSansAffectation() {
        List<Incendie> restants = new ArrayList<>();
        for (Incendie incendie : donnees.getIncendies()) {
            if (!incendie.estEteint() && !estAffecte(incendie)) {
                restants.add(incendie);
            }
        }
        return restants;
    }

    protected final List<Incendie> incendiesNonCouverts() {
        List<Incendie> restants = new ArrayList<>();
        for (Incendie incendie : donnees.getIncendies()) {
            if (!incendie.estEteint() && besoinRestant(incendie) > 0) {
                restants.add(incendie);
            }
        }
        return restants;
    }

    protected final int eauDisponible(Robot robot) {
        return robot.getTailleReservoir() < 0 ? Integer.MAX_VALUE : robot.getNbLitresRobot();
    }

    protected final Affectation affecterIncendie(Robot robot, Incendie incendie, long date) {
        int besoin = besoinRestant(incendie);
        int litres = eauDisponible(robot);
        if (besoin <= 0 || litres <= 0 || incendie.estEteint()) {
            return null;
        }
        List<Case> chemin = cheminVers(robot, incendie.getPosition());
        if (chemin == null) {
            return null;
        }

        long dateArrivee = programmerDeplacement(robot, chemin, date);
        long echeance = dateArrivee;
        int volumePlanifie = 0;
        int versements = 0;
        while (besoin > 0 && litres > 0 && versements < MAX_VERSEMENTS_PAR_AFFECTATION) {
            int verse = Math.min(volumeParVersement(robot, litres), litres);
            simulateur.ajouteEvenement(new EvenementIntervention(echeance, robot, incendie));
            besoin -= verse;
            litres -= verse;
            volumePlanifie += verse;
            versements++;
            echeance += robot.dureeDeversement();
        }
        return new Affectation(robot, incendie, volumePlanifie, echeance, litres == 0);
    }

    protected final Affectation affecterRechargement(Robot robot, long date) {
        Case pointDEau = pointDEauLePlusProche(robot);
        if (pointDEau == null) {
            return null;
        }
        List<Case> chemin = cheminVers(robot, pointDEau);
        if (chemin == null) {
            return null;
        }
        long dateArrivee = programmerDeplacement(robot, chemin, date);
        simulateur.ajouteEvenement(new Remplissage(dateArrivee, robot, donnees));
        return new Affectation(robot, null, 0, dateArrivee + robot.dureeRemplissage(), false);
    }

    protected final void rechargerRobotsVides(long date) {
        for (Robot robot : donnees.getRobots()) {
            if (estLibre(robot, date) && !robot.aDeLEau()) {
                Affectation affectation = affecterRechargement(robot, date);
                if (affectation != null) {
                    enregistrer(affectation);
                }
            }
        }
    }

    private List<Case> cheminVers(Robot robot, Case destination) {
        if (robot.getPosition().equals(destination)) {
            return Collections.emptyList();
        }
        List<Case> chemin = robot.cheminVers(destination, carte);
        return (chemin == null || chemin.isEmpty()) ? null : chemin;
    }

    private long programmerDeplacement(Robot robot, List<Case> chemin, long date) {
        long echeance = Math.max(date, robot.getDateDisponible());
        Case depart = robot.getPosition();
        for (Case etape : chemin) {
            long duree = Math.max(1L,
                    Math.round(robot.tempsDeDeplacement(depart, etape, carte.getTailleCases())));
            simulateur.ajouteEvenement(new Deplacement(echeance, robot, etape, donnees));
            echeance += duree;
            depart = etape;
        }
        return echeance;
    }

    private int volumeParVersement(Robot robot, int litres) {
        if (robot.getTailleReservoir() < 0) {
            return robot.getVolumeIntervention();
        }
        return Math.max(0, Math.min(robot.getVolumeIntervention(), litres));
    }

    protected final int versementsPour(Robot robot, int volume) {
        int parVersement = volumeParVersement(robot, eauDisponible(robot));
        if (parVersement <= 0 || volume <= 0) {
            return 0;
        }
        return (volume + parVersement - 1) / parVersement;
    }

    protected final Case pointDEauLePlusProche(Robot robot) {
        if (pointsDEauDuCycle.containsKey(robot)) {
            return pointsDEauDuCycle.get(robot);
        }
        Case meilleur = null;
        double meilleurTemps = Double.POSITIVE_INFINITY;
        double vitesseMax = vitesseMaximale(robot);
        for (Case candidat : pointsDeRechargement(robot)) {
            double borneMin = distance(robot.getPosition(), candidat)
                    * (carte.getTailleCases() / 1000.0) / vitesseMax * 3600.0;
            if (borneMin >= meilleurTemps) {
                continue;
            }
            double temps = robot.tempsPourAllerVers(candidat, carte);
            if (temps >= 0 && temps < meilleurTemps) {
                meilleurTemps = temps;
                meilleur = candidat;
            }
        }
        pointsDEauDuCycle.put(robot, meilleur);
        return meilleur;
    }

    private List<Case> pointsDeRechargement(Robot robot) {
        List<Case> points = pointsDeRechargement.get(robot);
        if (points == null) {
            points = new ArrayList<>();
            for (int ligne = 0; ligne < carte.getNbLignes(); ligne++) {
                for (int colonne = 0; colonne < carte.getNbColonnes(); colonne++) {
                    Case cas = carte.getCase(ligne, colonne);
                    if (peutRemplirDepuis(robot, cas)) {
                        points.add(cas);
                    }
                }
            }
            pointsDeRechargement.put(robot, points);
        }
        return points;
    }

    private boolean peutRemplirDepuis(Robot robot, Case cas) {
        if (!robot.autorisationDeplacement(cas.getNature())) {
            return false;
        }
        if (robot.autorisationDeplacement(NatureTerrain.EAU)) {
            return cas.getNature() == NatureTerrain.EAU;
        }
        for (Direction direction : Direction.values()) {
            if (carte.voisinExiste(cas, direction)
                    && carte.getVoisin(cas, direction).getNature() == NatureTerrain.EAU) {
                return true;
            }
        }
        return false;
    }

    private double vitesseMaximale(Robot robot) {
        double vitesseMax = 0.0;
        for (NatureTerrain nature : NatureTerrain.values()) {
            if (robot.autorisationDeplacement(nature)) {
                vitesseMax = Math.max(vitesseMax, robot.getVitesse(nature));
            }
        }
        return vitesseMax > 0 ? vitesseMax : 1.0;
    }

    private static int distance(Case depart, Case arrivee) {
        return Math.abs(depart.getLigne() - arrivee.getLigne())
                + Math.abs(depart.getColonne() - arrivee.getColonne());
    }

    protected static final class Affectation {

        private final Robot robot;
        private final Incendie incendie;
        private final int volumePlanifie;
        private final long dateFin;
        private final boolean reservoirVide;

        private Affectation(Robot robot, Incendie incendie, int volumePlanifie, long dateFin,
                boolean reservoirVide) {
            this.robot = robot;
            this.incendie = incendie;
            this.volumePlanifie = volumePlanifie;
            this.dateFin = dateFin;
            this.reservoirVide = reservoirVide;
        }

        public Robot getRobot() {
            return robot;
        }

        public Incendie getIncendie() {
            return incendie;
        }

        public int getVolumePlanifie() {
            return volumePlanifie;
        }

        public long getDateFin() {
            return dateFin;
        }

        public boolean isReservoirVide() {
            return reservoirVide;
        }

        @Override
        public String toString() {
            return "Affectation[" + robot.getClass().getSimpleName()
                    + " -> " + (incendie == null ? "rechargement"
                            : "incendie " + incendie.getPosition())
                    + ", volume = " + volumePlanifie + " L, fin = t = " + dateFin + "]";
        }
    }

    private static final class EvenementDecision extends Evenement {

        private final ChefPompier chef;

        private EvenementDecision(long date, ChefPompier chef) {
            super(date);
            this.chef = chef;
        }

        @Override
        public void execute() {
            chef.cycleDeDecision(getDate());
        }
    }
}
