import java.util.ArrayList;
import java.util.List;

public class DonneesSimulation {
    private final Carte carte;
    private final List<Incendie> incendies;
    private final List<Robot> robots;

    public DonneesSimulation(Carte carte, List<Incendie> incendies, List<Robot> robots) {
        if (carte == null || incendies == null || robots == null) {
            throw new IllegalArgumentException("La carte, les incendies et les robots sont obligatoires.");
        }
        this.carte = carte;
        this.incendies = new ArrayList<>(incendies);
        this.robots = new ArrayList<>(robots);
    }

    public Carte getCarte() {
        return carte;
    }

    public List<Incendie> getIncendies() {
        return incendies;
    }

    public List<Robot> getRobots() {
        return robots;
    }
}
