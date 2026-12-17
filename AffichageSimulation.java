
import gui.GUISimulator;
import gui.Rectangle;
import gui.Simulable;
import gui.Text;
import java.awt.Color;

public class AffichageSimulation implements Simulable{
    private GUISimulator gui;
    private DonneesSimulation donnees;
    private int tailleCasePixel;


    public AffichageSimulation(GUISimulator gui, DonneesSimulation donnees, int tailleCasePixel) { //si j'avais pas données simulation j'aurais du rajouter carte carte list<INcendie> List<Robot> etc....
        this.gui = gui;
        this.donnees = donnees;
        this.tailleCasePixel = tailleCasePixel;
        gui.setSimulable(this); //je n'ai pas compris ça à revoir. 
    }

    @Override //partie 1 il y a pas encore le temps ni une évolution de la simulation on vérifie que l'on sait lire les données et les afficher à l'écran. next() draw on ne change pas l'état. Durée de déplacement remplissage et faire avancer la simulation pas à pas c'est dans la partie 2. 
    public void next(){
        draw();
    }

    @Override 
    public void restart(){
        draw();
    }

    public void draw(){
        gui.reset();
        dessinerLaCarte();
        dessinerIncendies();
        dessinerRobots();
    }

    public void dessinerLaCarte(){
        Carte carte = donnees.getCarte();
        for(int lig = 0; lig < carte.getNbLignes(); lig ++){
            for(int col = 0; col < carte.getNbColonnes(); col ++){
                Case c = carte.getCase(lig, col);
                int x = col * tailleCasePixel + tailleCasePixel/2; //car rectangle dessiner à partir de son centre
                int y = lig * tailleCasePixel + tailleCasePixel/2;
                Color couleur = couleurNature(c.getNature());

                gui.addGraphicalElement(new Rectangle(x, y, Color.DARK_GRAY, couleur, tailleCasePixel));

            }
        }
    }


    public void dessinerIncendies() {
        for (Incendie incen : donnees.getIncendies()) {
            if (!incen.estEteint()) {
                Case pos = incen.getPosition();
                int x = pos.getColonne() * tailleCasePixel + tailleCasePixel / 2;
                int y = pos.getLigne() * tailleCasePixel + tailleCasePixel / 2;

                gui.addGraphicalElement(new Rectangle(x, y, Color.RED, Color.RED, tailleCasePixel / 2));
            }
        }
    }


    public void dessinerRobots() {
        for (Robot r : donnees.getRobots()) {
            Case pos = r.getPosition();
            int x = pos.getColonne() * tailleCasePixel + tailleCasePixel / 2;
            int y = pos.getLigne() * tailleCasePixel + tailleCasePixel / 2;

            gui.addGraphicalElement(new Text(x, y, Color.BLACK, etiquetteRobot(r)));
        }
    }


    public Color couleurNature(NatureTerrain nature) {
        switch (nature) {
            case EAU:
                return new Color(65, 135, 220);
            case FORET:
                return new Color(45, 130, 55);
            case ROCHE:
                return new Color(135, 135, 135);
            case HABITAT:
                return new Color(210, 175, 115);
            case TERRAIN_LIBRE:
            default:
                return new Color(235, 230, 210);
        }
    }


    public String etiquetteRobot(Robot r) {
        if (r instanceof Drone) {
            return "D";
        }
        if (r instanceof RobotRoue) {
            return "R";
        }
        if (r instanceof RobotChenilles) {
            return "C";
        }
        return "P";
    }

}


