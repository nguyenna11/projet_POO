public class RobotPattes extends Robot {
    public RobotPattes(Case position) {
        super(position, 10, -1, 30);
    }

    @Override
    public double getVitesse(NatureTerrain nature) {
        return nature == NatureTerrain.ROCHE ? 10 : getVitesseBase();
    }

    @Override
    public int deverserEau() {
        return getVolumeIntervention();
    }

    @Override
    public void remplirReservoir() {
    }

    @Override
    public boolean autorisationDeplacement(NatureTerrain nature) {
        return nature != NatureTerrain.EAU;
    }

    @Override
    public boolean peutSeRemplir(Carte carte) {
        return false;
    }

    @Override
    public long dureeDeversement() {
        return 1;
    }

    @Override
    public long dureeRemplissage() {
        return 0;
    }
}
