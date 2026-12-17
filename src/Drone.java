public class Drone extends Robot {
    private static final int CAPACITE_MAX = 10000;
    private static final double VITESSE_MAX = 150;

    public Drone(Case position) {
        this(position, 100);
    }

    public Drone(Case position, double vitesse) {
        super(position, CAPACITE_MAX, CAPACITE_MAX, vitesse);
        if (vitesse > VITESSE_MAX) {
            throw new IllegalArgumentException("La vitesse du drone ne peut pas dépasser 150 km/h.");
        }
    }

    @Override
    public double getVitesse(NatureTerrain nature) {
        return getVitesseBase();
    }

    @Override
    public int deverserEau() {
        int volume = getNbLitresRobot();
        if (volume <= 0) {
            throw new IllegalStateException("Le réservoir du drone est vide.");
        }
        setNbLitresRobot(0);
        return volume;
    }

    @Override
    public void remplirReservoir() {
        setNbLitresRobot(CAPACITE_MAX);
    }

    @Override
    public boolean autorisationDeplacement(NatureTerrain nature) {
        return nature != null;
    }

    @Override
    public boolean peutSeRemplir(Carte carte) {
        return getPosition().getNature() == NatureTerrain.EAU;
    }

    @Override
    public long dureeDeversement() {
        return 30;
    }

    @Override
    public long dureeRemplissage() {
        return 30 * 60;
    }
}
