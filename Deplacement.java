
public class Deplacement extends Evenement{

    private Robot robot;
    private Case c;
    private DonneesSimulation donnees;

    public Deplacement(long date,Robot robot, Case casearrivee, DonneesSimulation donnees){
        super(date);
        this.robot = robot;
        this.c = casearrivee;
        this.donnees = donnees;
    }


    @Override
    public void execute(){
    Carte carte = donnees.getCarte();
    Case depart = robot.getPosition();
    int distanceCases = Math.abs(depart.getLigne() - c.getLigne())
            + Math.abs(depart.getColonne() - c.getColonne());
    if(!carte.caseExiste(c) || distanceCases != 1 || !robot.autorisationDeplacement(c.getNature())){
        System.out.println("Déplacement impossible vers la case " + c);
        return;
    }

    if(!robot.estDisponible(this.getDate())){
            System.out.println("Le robot est occupé jusqu'à t = " + robot.getDateDisponible());
            return;
        }

    long dureeArrondie = Math.max(1L,
            Math.round(robot.tempsDeDeplacement(depart, c, carte.getTailleCases())));

    robot.setPosition(c);
    robot.setDateDisponible(this.getDate() + dureeArrondie);
    System.out.println("Le robot est déplacé en (" + c.getLigne() + "," + c.getColonne() + ")");

    }
    
}
