
import gui.GUISimulator;
import java.awt.Color;

public class TestScenario1{

    
    public static void chargerScenario(Simulateur simulateur) {


        DonneesSimulation donnees = simulateur.getDonnees();
        Carte carte = donnees.getCarte();
        Robot robot = donnees.getRobots().get(1); // robot roue R en (6,5)
        long t = 1;
        long pas = 500;

  
        Case c55 = carte.getVoisin(robot.getPosition(), Direction.NORD);       // on va sur la case feu en (5,5)
        simulateur.ajouteEvenement(new Deplacement(t, robot, c55, donnees));
        t += pas;

        for (int i = 0; i < 50; i++) { // Verser 5000 L il en restera 3000L après
            simulateur.ajouteEvenement(new VerserEau(t, robot, donnees));
            t += robot.dureeDeversement();
        }

        t += pas;
        Case c54 = carte.getVoisin(c55, Direction.OUEST);
        Case c53 = carte.getVoisin(c54, Direction.OUEST); //charger à coté d'une case eau (5,5) -> (5,4) -> (5,3)
        simulateur.ajouteEvenement(new Deplacement(t, robot, c54, donnees));
        t += pas;
        simulateur.ajouteEvenement(new Deplacement(t, robot, c53, donnees));
        t += pas;
        simulateur.ajouteEvenement(new Remplissage(t, robot, donnees));  //remplir le réservoir
        t += robot.dureeRemplissage() + pas;
        simulateur.ajouteEvenement(new Deplacement(t, robot, c54, donnees)); //On revient sur la case en feu pour l'éteindre
        t += pas;
        simulateur.ajouteEvenement(new Deplacement(t, robot, c55, donnees));
        t += pas;

        for (int i = 0; i < 30; i++) {    //On verse les 3000l et le feu s'éteint 
            simulateur.ajouteEvenement(new VerserEau(t, robot, donnees));
            t += robot.dureeDeversement();
        }

    }


    public static void main(String[] args) { 
        GUISimulator gui = new GUISimulator(800, 600, Color.BLACK);
        Simulateur simulateur = new Simulateur(gui, "cartes/carteSujet.map");
        chargerScenario(simulateur); //j'ai du modifié ça et rajouter une méthode chargerScenario car sinon à chaque fois que je faisais début et donc restart() ça remettait bien la map mais par contre ça ne rechargait pas tous les évenements donc au lieu de les réecrie tous dans restart() on va appeler la méthode chargerScenario().
        simulateur.draw();
    }

}


