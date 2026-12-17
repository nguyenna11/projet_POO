public class RobotRoue extends Robot {
    private static final int CAPACITE_MAX = 5000;

    public RobotRoue(Case position) {
        this(position, 80);
    }

    public RobotRoue(Case position, double vitesse) {
        super(position, 100, CAPACITE_MAX, vitesse);
    }

    @Override
    public double getVitesse(NatureTerrain nature) {
        return getVitesseBase();
    }

    @Override
    public int deverserEau() {
        int volume = Math.min(getVolumeIntervention(), getNbLitresRobot());
        if (volume <= 0) {
            throw new IllegalStateException("Le réservoir du robot à roues est vide.");
        }
        setNbLitresRobot(getNbLitresRobot() - volume);
        return volume;
    }

    @Override
    public void remplirReservoir() {
        setNbLitresRobot(CAPACITE_MAX);
    }

    @Override
    public boolean autorisationDeplacement(NatureTerrain nature) {
        return nature == NatureTerrain.TERRAIN_LIBRE || nature == NatureTerrain.HABITAT;
    }

    @Override
    public boolean peutSeRemplir(Carte carte) {
        return estAProximiteDeLEau(carte);
    }

    @Override
    public long dureeDeversement() {
        return 5;
    }

    @Override
    public long dureeRemplissage() {
        return 10 * 60;
    }
}
