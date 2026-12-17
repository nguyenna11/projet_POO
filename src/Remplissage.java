public class Remplissage extends Evenement {
    private final Robot robot;
    private final DonneesSimulation donnees;

    public Remplissage(long date, Robot robot, DonneesSimulation donnees) {
        super(date);
        if (robot == null || donnees == null) {
            throw new IllegalArgumentException("Le robot et les données de simulation sont obligatoires.");
        }
        this.robot = robot;
        this.donnees = donnees;
    }

    @Override
    public void execute() {
        if (!robot.estDisponible(getDate())) {
            System.out.println("Le robot est occupé jusqu'à t = " + robot.getDateDisponible());
            return;
        }
        if (!robot.peutSeRemplir(donnees.getCarte())) {
            System.out.println("Le robot ne peut pas se remplir depuis cette position.");
            return;
        }
        robot.remplirReservoir();
        robot.setDateDisponible(getDate() + robot.dureeRemplissage());
    }
}
