

import java.util.List;

public interface StrategieChemin { //interface au cas où on veut faire autre chose que Dijkstra
    
    List<Case> plusCourtChemin(Robot robot, Case dest, Carte carte); //liste ordonnée des cases que doit parcourir le robot retourne une liste vide si le chemin n'existe pas. 

    double tempsChemin(Robot robot, Case destination, Carte carte);
}
