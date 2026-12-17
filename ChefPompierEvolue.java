public class ChefPompierEvolue extends ChefPompier {

    public ChefPompierEvolue(DonneesSimulation donnees, Simulateur simulateur, long pasDecision) {
        super(donnees, simulateur, pasDecision);
    }

    public ChefPompierEvolue(DonneesSimulation donnees, Simulateur simulateur) {
        super(donnees, simulateur);
    }

    @Override
    public void planifierActions(long dateCourante) {
        rechargerRobotsVides(dateCourante);

        for (Incendie incendie : incendiesSansAffectation()) {
            Robot choisi = null;
            double meilleurTemps = Double.POSITIVE_INFINITY; //FAAAAAH
            for (Robot robot : getDonnees().getRobots()) {
                if (!estLibre(robot, dateCourante) || !robot.aDeLEau()) {
                    continue;
                }
                double temps = robot.tempsPourAllerVers(incendie.getPosition(), getCarte());
                if (temps >= 0 && temps < meilleurTemps) {
                    meilleurTemps = temps;
                    choisi = robot;
                }
            }
            if (choisi == null) {
                continue;
                           }
            Affectation affectation = affecterIncendie(choisi, incendie, dateCourante);
            if (affectation != null) {
                enregistrer(affectation);
            }
        }
    }
}
