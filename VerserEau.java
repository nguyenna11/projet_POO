
public class VerserEau extends Evenement {

    private Robot robot;
    private DonneesSimulation donnees;


    public VerserEau(long date, Robot robot, DonneesSimulation donnees){
        super(date);
        this.robot = robot;
        this.donnees = donnees;
    }

    @Override 
    public void execute(){

        if (robot == null || donnees == null || donnees.getIncendies() == null) {
            return;
        }

        if(!robot.estDisponible(this.getDate())){ //rajout pour la durée de déversement
            System.out.println("Le robot est ocuupé jusqu'à t = " + robot.getDateDisponible());
            return;
        }

        for(Incendie inc : donnees.getIncendies()){
            if (inc != null && inc.estSurIncendie(robot) && !inc.estEteint() && robot.aDeLEau()) {
                inc.diminuerEau(robot.deverserEau());
                robot.setDateDisponible(this.getDate() + robot.dureeDeversement()); //rajout pour la durée de déversement
                break; // car il n'y a plus qu'un seul incendie par case. 
            }
        }
    }
    
}

