
import gui.GUISimulator; 
import java.awt.Color; 
import java.util.List; 

public class TestCheminDijkstra { 

    public static void testScenarioDijkstra(Simulateur simulateur){
        DonneesSimulation donnees = simulateur.getDonnees();
        Carte carte = donnees.getCarte(); 
        Robot robot = donnees.getRobots().get(1); 
        Case destination = carte.getCase(6,0); 

        StrategieChemin dijkstra = new Dijkstra(); 
        List<Case> chemin = dijkstra.plusCourtChemin(robot, destination, carte); 
        double tempsEstime = robot.tempsPourAllerVers(destination, carte); 

        System.out.println("Départ : " + robot.getPosition() + " -> Destination : " + destination); 
        System.out.println("Nombre d'étapes : " + chemin.size()); 
        System.out.println("Chemin : " + chemin); 
        System.out.println("Temps estimé : " + tempsEstime); 

        robot.allerVers(destination, carte, simulateur, donnees); 
    }


    public static void main(String[] args) { //Le scénario est réinitialisé en même temps que le simulateur.
        GUISimulator gui = new GUISimulator(800, 600, Color.BLACK);
        Simulateur simulateur = new Simulateur(gui, "cartes/carteSujet.map"); 
        testScenarioDijkstra(simulateur);
        simulateur.draw();
    }
}


