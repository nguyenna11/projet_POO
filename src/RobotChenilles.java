public class RobotChenilles extends Robot {
    private static final int CAPACITE_MAX = 2000;
    private static final double VITESSE_MAX = 80;

    public RobotChenilles(Case position) {
        this(position, 60);
    }

    public RobotChenilles(Case position, double vitesse) {
        super(position, 100, CAPACITE_MAX, vitesse);
        if (vitesse > VITESSE_MAX) {
            throw new IllegalArgumentException("La vitesse du robot à chenilles ne peut pas dépasser 80 km/h.");
        }
    }

    @Override
    public double getVitesse(NatureTerrain nature) {
        return nature == NatureTerrain.FORET ? getVitesseBase() / 2.0 : getVitesseBase();
    }

    @Override
    public int deverserEau() {
        int volume = Math.min(getVolumeIntervention(), getNbLitresRobot());
        if (volume <= 0) {
            throw new IllegalStateException("Le réservoir du robot à chenilles est vide.");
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
        return nature != NatureTerrain.EAU && nature != NatureTerrain.ROCHE;
    }

    @Override
    public boolean peutSeRemplir(Carte carte) {
        return estAProximiteDeLEau(carte);
    }

    @Override
    public long dureeDeversement() {
        return 8;
    }

    @Override
    public long dureeRemplissage() {
        return 5 * 60;
    }
}
