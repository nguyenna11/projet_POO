public class EvenementRemplir extends Evenement{
    private Robot robot;
    private Carte carte;
    
    public EvenementRemplir(long date,Robot robot,Carte carte){
        super(date);
        this.robot = robot;
        this.carte = carte;
    }

    @Override 
    public void execute(){
        if (!robot.estDisponible(getDate())) {
            return;
        }
        if (robot.peutSeRemplir(carte)) {
            robot.remplirReservoir();
            robot.setDateDisponible(getDate() + robot.dureeRemplissage());
        }
    }
}
