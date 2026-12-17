import java.util.Collections;
import java.util.List;

public class TestRobots {
    public static void main(String[] args) throws Exception {
        Case libre = new Case(0, 0, NatureTerrain.TERRAIN_LIBRE);
        Case eau = new Case(0, 1, NatureTerrain.EAU);
        Case foret = new Case(1, 0, NatureTerrain.FORET);
        Case roche = new Case(1, 1, NatureTerrain.ROCHE);
        Carte carte = new Carte(2, 2, 1000);
        carte.setCase(0, 0, libre);
        carte.setCase(0, 1, eau);
        carte.setCase(1, 0, foret);
        carte.setCase(1, 1, roche);

        Drone drone = new Drone(eau);
        check(drone.getVitesse(NatureTerrain.ROCHE) == 100, "drone speed");
        check(drone.peutSeRemplir(carte), "drone fills on water");
        check(drone.deverserEau() == 10000 && !drone.aDeLEau(), "drone empties tank");

        RobotRoue roues = new RobotRoue(libre);
        check(roues.getVitesse(NatureTerrain.TERRAIN_LIBRE) == 80, "wheel speed");
        check(!roues.autorisationDeplacement(NatureTerrain.FORET), "wheel terrain restriction");
        check(roues.peutSeRemplir(carte), "wheel refills next to water");
        check(roues.deverserEau() == 100 && roues.getNbLitresRobot() == 4900, "wheel intervention");

        RobotChenilles chenilles = new RobotChenilles(libre);
        check(chenilles.getVitesse(NatureTerrain.FORET) == 30, "track speed in forest");
        check(!chenilles.autorisationDeplacement(NatureTerrain.EAU)
                && !chenilles.autorisationDeplacement(NatureTerrain.ROCHE), "track terrain restrictions");
        check(chenilles.deverserEau() == 100 && chenilles.getNbLitresRobot() == 1900, "track intervention");

        RobotPattes pattes = new RobotPattes(libre);
        check(pattes.getVitesse(NatureTerrain.ROCHE) == 10, "leg speed on rock");
        check(!pattes.autorisationDeplacement(NatureTerrain.EAU), "leg terrain restriction");
        check(pattes.getTailleReservoir() == -1 && pattes.aDeLEau()
                && !pattes.peutSeRemplir(carte) && pattes.deverserEau() == 10, "unlimited leg robot");

        Carte cheminCarte = new Carte(2, 2, 1000);
        Case[][] cases = {
            {new Case(0, 0, NatureTerrain.TERRAIN_LIBRE), new Case(0, 1, NatureTerrain.TERRAIN_LIBRE)},
            {new Case(1, 0, NatureTerrain.TERRAIN_LIBRE), new Case(1, 1, NatureTerrain.HABITAT)}
        };
        for (int ligne = 0; ligne < cases.length; ligne++) {
            for (int colonne = 0; colonne < cases[ligne].length; colonne++) {
                cheminCarte.setCase(ligne, colonne, cases[ligne][colonne]);
            }
        }
        RobotRoue robotChemin = new RobotRoue(cases[0][0]);
        List<Case> chemin = new Dijkstra().plusCourtChemin(robotChemin, cases[1][1], cheminCarte);
        check(chemin.size() == 2, "shortest path");
        check(robotChemin.getPosition().equals(cases[0][0]), "path search preserves robot position");
        check(robotChemin.tempsPourAllerVers(cases[1][1], cheminCarte) > 0, "path travel time");

        DonneesSimulation donnees = LecteurDonnees.creeDonnees("cartes/carteSujet.map");
        check(donnees.getRobots().size() == 3 && donnees.getIncendies().size() == 6, "sample map loading");

        DonneesSimulation cheminDonnees = new DonneesSimulation(
                cheminCarte, Collections.emptyList(), Collections.singletonList(robotChemin));
        Simulateur simulateur = new Simulateur();
        robotChemin.allerVers(cases[1][1], cheminCarte, simulateur, cheminDonnees);
        check(simulateur.getEvenements().size() == 2, "movement events are scheduled");
        simulateur.executeProchainEvent();
        simulateur.executeProchainEvent();
        check(robotChemin.getPosition().equals(cases[1][1]), "scheduled movement reaches destination");
    }

    private static void check(boolean condition, String test) {
        if (!condition) {
            throw new AssertionError("Échec du test : " + test);
        }
    }
}
