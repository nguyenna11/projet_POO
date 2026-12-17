public class ChefPompierElementaire extends ChefPompier {

    public ChefPompierElementaire(DonneesSimulation donnees, Simulateur simulateur, long pasDecision) {
        super(donnees, simulateur, pasDecision);
    }

    public ChefPompierElementaire(DonneesSimulation donnees, Simulateur simulateur) {
        super(donnees, simulateur);
    }

    @Override
    public void planifierActions(long dateCourante) {
        for (Incendie incendie : incendiesSansAffectation()) {
            for (Robot robot : getDonnees().getRobots()) {
                if (!estLibre(robot, dateCourante)) {
                    continue;
                }
                if (!robot.aDeLEau()) {
                    rendreIndisponible(robot);
                    continue;
                }
                Affectation affectation = affecterIncendie(robot, incendie, dateCourante);
                if (affectation == null) {
                    continue;
                }
                enregistrer(affectation);
                if (affectation.isReservoirVide()) {
                    rendreIndisponible(robot);
                }
                break;
            }
        }
    }
}
