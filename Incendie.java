public class Incendie {
    private final Case position;
    private int intensite;

    public Incendie(Case position, int intensite) {
        if (position == null) {
            throw new IllegalArgumentException("La position de l'incendie est obligatoire.");
        }
        this.position = position;
        setIntensite(intensite);
    }

    public Case getPosition() {
        return position;
    }

    public Case getIncendie() {
        return position;
    }

    public int getIntensite() {
        return intensite;
    }

    public void setIntensite(int intensite) {
        if (intensite < 0) {
            throw new IllegalArgumentException("L'intensité ne peut pas être négative.");
        }
        this.intensite = intensite;
    }

    public void diminuerEau(int volume) {
        if (volume < 0) {
            throw new IllegalArgumentException("Le volume versé ne peut pas être négatif.");
        }
        intensite = Math.max(0, intensite - volume);
    }

    public void eteindre(int volume) {
        diminuerEau(volume);
    }

    public boolean estEteint() {
        return intensite == 0;
    }

    public boolean estSurIncendie(Robot robot) {
        return robot != null && position.memeCase(robot.getPosition());
    }
}
