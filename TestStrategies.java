import java.util.List;

public class TestStrategies {

    private static final long DATE_MAX = 200000L;

    private interface FabriqueChef {
        ChefPompier creer(DonneesSimulation donnees, Simulateur simulateur);
    }

    public static void main(String[] args) throws Exception {
        String carte = args.length > 0 ? args[0] : "cartes/carteSujet.map";
        String choix = args.length > 1 ? args[1] : "toutes";

        if (choix.equals("toutes") || choix.equals("elementaire")) {
            executer(carte, "Élémentaire", ChefPompierElementaire::new);
        }
        if (choix.equals("toutes") || choix.equals("evolue")) {
            executer(carte, "Évoluée", ChefPompierEvolue::new);
        }
        if (choix.equals("toutes") || choix.equals("global")) {
            executer(carte, "Globale", ChefPompierGlobal::new);
        }
    }

    private static void executer(String cheminCarte, String nom, FabriqueChef fabrique)
            throws Exception {
        DonneesSimulation donnees = LecteurDonnees.creeDonnees(cheminCarte);
        Simulateur simulateur = new Simulateur();
        ChefPompier chef = fabrique.creer(donnees, simulateur);
        chef.demarrer();

        long evenements = 0;
        while (!simulateur.simulationTerminee() && simulateur.getDateCourante() < DATE_MAX) {
            simulateur.executeProchainEvent();
            evenements++;
        }

        List<Incendie> incendies = donnees.getIncendies();
        int restants = 0;
        int eauRestante = 0;
        for (Incendie incendie : incendies) {
            if (!incendie.estEteint()) {
                restants++;
                eauRestante += incendie.getIntensite();
            }
        }
        System.out.println("Stratégie " + nom + " (" + cheminCarte + ")");
        System.out.println("Incendies éteints : " + (incendies.size() - restants) + "/" + incendies.size()
                + (restants == 0 ? "" : " (reste " + eauRestante + " L, chef terminé : "
                        + chef.estTermine() + ")"));
        System.out.println("Date de fin : t = " + simulateur.getDateCourante()
                + " s ; évènements exécutés : " + evenements);
    }
}
