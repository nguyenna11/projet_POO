public class EvenementDirection extends Evenement{
    private Robot robot;
    private Direction direction;
    private Carte carte;

    public EvenementDirection(long date,Robot robot,Direction direction, Carte carte){
        super(date);
        this.robot = robot;
        this.direction = direction;
        this.carte =carte;
    }

    @Override 
    public void execute(){
        Case position = robot.getPosition();
        if (!robot.estDisponible(getDate())) {
            return;
        }
        if (!carte.voisinExiste(position,direction)){
            throw new IllegalArgumentException("Le déplacement est hors de la carte !");
        }
        Case destination = carte.getVoisin(position, direction);
        if (!robot.autorisationDeplacement(destination.getNature())) {
            throw new IllegalArgumentException("Le terrain n'est pas accessible à ce robot.");
        }
        robot.setPosition(destination);
        robot.setDateDisponible(getDate() + Math.max(1L,
                Math.round(robot.tempsDeDeplacement(position, destination, carte.getTailleCases()))));
    }
}
