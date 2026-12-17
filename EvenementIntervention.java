public class EvenementIntervention extends Evenement{
    private Robot robot;
    private Incendie incendie;

    public EvenementIntervention(long date,Robot robot,Incendie incendie){
        super(date);
        this.robot =robot;
        this.incendie = incendie;
    }

    @Override 
    public void execute(){ 
       if(!incendie.estSurIncendie(robot)){
            throw new IllegalArgumentException("Le robot n'est pas sur la case incendie !");
       }
       if (incendie.estEteint() || !robot.estDisponible(getDate()) || !robot.aDeLEau()) {
           return;
       }
       incendie.diminuerEau(robot.deverserEau());
       robot.setDateDisponible(getDate() + robot.dureeDeversement());
    } 
}
