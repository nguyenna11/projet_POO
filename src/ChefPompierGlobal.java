import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChefPompierGlobal extends ChefPompier {

    public ChefPompierGlobal(DonneesSimulation donnees, Simulateur simulateur, long pasDecision) {
        super(donnees, simulateur, pasDecision);
    }

    public ChefPompierGlobal(DonneesSimulation donnees, Simulateur simulateur) {
        super(donnees, simulateur);
    }

    @Override
    public void planifierActions(long dateCourante) {
        rechargerRobotsVides(dateCourante);

        List<Candidat> candidats = new ArrayList<>();
        for (Robot robot : getDonnees().getRobots()) {
            if (!estLibre(robot, dateCourante) || !robot.aDeLEau()) {
                continue;
            }
            for (Incendie incendie : incendiesNonCouverts()) {
                double cout = estimerCout(robot, incendie);
                if (cout < Double.POSITIVE_INFINITY) {
                    candidats.add(new Candidat(robot, incendie, cout));
                }
            }
        }
        Collections.sort(candidats);

        for (Candidat candidat : candidats) {
            Robot robot = candidat.getRobot();
            Incendie incendie = candidat.getIncendie();
            if (!estLibre(robot, dateCourante) || !robot.aDeLEau()) {
                continue;
            }
            if (incendie.estEteint() || besoinRestant(incendie) <= 0) {
                continue;
            }
            Affectation affectation = affecterIncendie(robot, incendie, dateCourante);
            if (affectation != null) {
                enregistrer(affectation);
            }
        }
    }

    private double estimerCout(Robot robot, Incendie incendie) {
        double trajet = robot.tempsPourAllerVers(incendie.getPosition(), getCarte());
        int besoin = besoinRestant(incendie);
        int eau = eauDisponible(robot);
        if (trajet < 0 || besoin <= 0 || eau <= 0) {
            return Double.POSITIVE_INFINITY;
        }

        int livrable = Math.min(besoin, eau);
        double cout = trajet + versementsPour(robot, livrable) * (double) robot.dureeDeversement();
        if (besoin > eau) {
            int rechargements = (besoin + eau - 1) / eau - 1;
            cout += rechargements * coutRechargement(robot);
        }
        return cout;
    }

    private double coutRechargement(Robot robot) {
        Case pointDEau = pointDEauLePlusProche(robot);
        double allerRetour = 0.0;
        if (pointDEau != null) {
            double aller = robot.tempsPourAllerVers(pointDEau, getCarte());
            if (aller > 0) {
                allerRetour = 2 * aller;
            }
        }
        return robot.dureeRemplissage() + allerRetour;
    }

    private static final class Candidat implements Comparable<Candidat> {

        private final Robot robot;
        private final Incendie incendie;
        private final double cout;

        private Candidat(Robot robot, Incendie incendie, double cout) {
            this.robot = robot;
            this.incendie = incendie;
            this.cout = cout;
        }

        public Robot getRobot() {
            return robot;
        }

        public Incendie getIncendie() {
            return incendie;
        }

        @Override
        public int compareTo(Candidat autre) {
            return Double.compare(cout, autre.cout);
        }
    }
}
