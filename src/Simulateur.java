import gui.GUISimulator;
import gui.Rectangle;
import gui.Simulable;
import gui.Text;
import java.awt.Color;
import java.util.PriorityQueue;
import java.util.Queue;

public class Simulateur implements Simulable{ //horloge interne la date courante de la simulation horloge change au moment ou l'on traite l'évent suivant 

    private Queue<Evenement> event;

    private long dateCourante; 
    private DonneesSimulation donnees; //rajout
    private GUISimulator gui; //rajout
    private String cheminCarte; //rajout
    //date est fixé sur l'événement tandis que dateCourant est l'horloge global qui suit l'avancement de la simulation
    private int tailleCasePixel = 30; //rajout
    
    public Simulateur(GUISimulator gui, String cheminCarte){ //surchage de constructeur 
        this.gui = gui; //ajout
        this.cheminCarte = cheminCarte; //ajout
        this.event = new PriorityQueue<Evenement>();
        // on enlève ça pour le gui.Simulator this.dateCourante = 0;
        if (this.gui != null) {
            this.gui.setSimulable(this);
        }
        try{
            initialiser();
        }
        catch(Exception e){
            e.printStackTrace();
        }
        
    }

    public Simulateur(){ //au début j'avais mis date ici mais inutile
        this.event = new PriorityQueue<Evenement>();
        this.dateCourante = 0;
    }

    public void initialiser() throws Exception{
        this.dateCourante = 0;
        this.event.clear();
        if (this.cheminCarte != null) {
            this.donnees = LecteurDonnees.creeDonnees(this.cheminCarte);
        }
        draw();
    }

    public DonneesSimulation getDonnees() {
        return donnees;
    }

    public long getDateCourante(){
        return dateCourante;
    }

    public Queue<Evenement> getEvenements(){
        return event;
    }

    public void ajouteEvenement(Evenement e){
        if(e != null){
             event.add(e);
        }
    }

  
    public void incrementeDate(){
        dateCourante ++; //Evenement.getdate() = Evenement.getdate() + 1; //utile que si un jour je ne suis plus en temps discret pas à pas mais pour l'instant ça ne sert à rien 
    }

    public void executeProchainEvent(){
        if(event.isEmpty()){
            return;
        }
        Evenement prochainEvent = event.poll();
        if(prochainEvent.getDate() > dateCourante){
            dateCourante = prochainEvent.getDate();
        }
        prochainEvent.execute();
    }


    public boolean simulationTerminee(){
        if(!event.isEmpty()){
            return false;
        }
        return true;
    }

    // @Override pour avancer pas à pas à chaque fois que l'on appuie sur next()
    // public void next(){
    //     if(!simulationTerminee()){
    //         executeProchainEvent();
    //     }
    //     draw();
    // }

    @Override
    public void next() {
        if (!simulationTerminee()) {
            incrementeDate();
            while (!event.isEmpty() && event.peek().getDate() <= dateCourante) {
                Evenement e = event.poll();
                if(e != null){
                    e.execute();
                }
            }
        }
        draw();
    }



    @Override
    public void restart() {
        try {
            initialiser();
            //TestScenario1.chargerScenario(this); 
            TestCheminDijkstra.testScenarioDijkstra(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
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
