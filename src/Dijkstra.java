

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.Queue;


public class Dijkstra implements StrategieChemin{
    
    @Override
    public List<Case> plusCourtChemin(Robot robot, Case desti, Carte carte){
        List<Case> chemin = new ArrayList<>();
        if (robot == null || desti == null || carte == null) {
            return chemin;
        }

        Case depart = robot.getPosition();

        if(depart.equals(desti)){ //robot déjà sur la destination c'est finit
            return chemin;
        }


        Map<Case, Double> dist = new HashMap<>(); //meilleur temps connu pour aller d'une case départ à une case donnée, hashmap car association clé valeur
        Map<Case, Case> parents = new HashMap<>(); //collection qui permet de retenir par quelle case on est arrivé, hashmap car association clé valeur
        Queue<Sommet> file = new PriorityQueue<>(); //file d'attente qui fait sortir en premier la case avec le plus petit temps, priorityqueue car dans dijstra on veut toujours prendre le premier Sommet qui a le plus petit temps
        Set<Case> visites = new HashSet<>(); //liste des cases déjà traité et Hashset car pas de doublon et pour contains() très rapide

        dist.put(depart,0.0); //temps de départ à départ bah c'est forcément nul
        file.add(new Sommet(depart, 0.0));

        int tailleCase = carte.getTailleCases();
        if (!carte.caseExiste(depart) || !carte.caseExiste(desti)) {
            return chemin;
        }

        while(!file.isEmpty()){ //on ne s'arrête que quand il ya plus de sommets dans la file
            Sommet courant = file.poll(); //courant contient le sommet avec le plus petit temps
            Case u = courant.caseCourante;

            if(visites.contains(u)){
                continue;
            }
            visites.add(u);

            if(u.equals(desti)){
                break;
            }
            for(Direction dir : Direction.values()){ //je parcours tous les voisins de u
                if(!carte.voisinExiste(u,dir)){
                    continue;
                }

                Case v = carte.getVoisin(u,dir); //on récup la case voisine la direction dir
                if(visites.contains(v) || !robot.autorisationDeplacement(v.getNature())){
                    continue; //cas ou le voisin est déjà visité ou si le robot ne peut pas y aller
                }

                double tempsDep = robot.tempsDeDeplacement(u, v, tailleCase);
                double nouvTemps = dist.get(u) + tempsDep; //temps total du départ à u +  de u à v;
                boolean meilleurTemps = false;

                if(!dist.containsKey(v)){
                    meilleurTemps = true; // il n'y avait pas de chemin existant
                }

                else if(nouvTemps < dist.get(v)){
                    meilleurTemps = true;
                }

                if(meilleurTemps){
                    dist.put(v,nouvTemps);
                    parents.put(v,u); //pour aller à v au plus vite on vient de u;
                    file.add(new Sommet(v, nouvTemps));
                }


            }
        }

        if(!dist.containsKey(desti)){
            return chemin; // on a pas trouvé de chemin on renvoie du vide
        }

        Case courante = desti; // on va reconstruire le chemin en partant de la fin et en allant vers le début.
        while(!courante.equals(depart)){
            chemin.add(courante);
            courante = parents.get(courante);
        }

        Collections.reverse(chemin); // on inverse la array list pour trouver le chemin dans le bon ordre 
        return chemin;

    }

    @Override
    public double tempsChemin(Robot robot, Case desti, Carte carte){
        if (robot == null || desti == null || carte == null) {
            return -1;
        }

        Case depart = robot.getPosition();

        if (!carte.caseExiste(depart) || !carte.caseExiste(desti)) {
            return -1;
        }

        if(depart.equals(desti)){
            return 0; // le temps est de 0 si on est déjà sur la destination
        }

        Map<Case, Double> dist = new HashMap<>(); //meilleur temps connu pour aller d'une case départ à une case donnée
        Queue<Sommet> file = new PriorityQueue<>(); //file d'attente qui fait sortir en premier la case avec le plus petit temps
        Set<Case> visites = new HashSet<>(); //liste des cases déjà traité


        dist.put(depart,0.0);
        file.add(new Sommet(depart, 0.0));
        int tailleCase = carte.getTailleCases();


        while(!file.isEmpty()){ //on ne s'arrête que quand il ya plus de sommets dans la file
            Sommet courant = file.poll(); //courant contient le sommet avec le plus petit temps
            Case u = courant.caseCourante;

            if(visites.contains(u)){
                continue;
            }
            visites.add(u);

            if(u.equals(desti)){ //différent par rapport à au dessus
                return dist.get(desti);
            }

            for(Direction dir : Direction.values()){ //je parcours tous les voisins de u
                if(!carte.voisinExiste(u,dir)){
                    continue;
                }

                Case v = carte.getVoisin(u,dir); //on récup la case voisine la direction dir
                if(visites.contains(v) || !robot.autorisationDeplacement(v.getNature())){
                    continue; //cas ou le voisin est déjà visité ou si le robot ne peut pas y aller
                }

                double tempsDep = robot.tempsDeDeplacement(u, v, tailleCase);
                double nouvTemps = dist.get(u) + tempsDep; //temps total du départ à u +  de u à v;
                boolean meilleurTemps = false;

                if(!dist.containsKey(v)){
                    meilleurTemps = true; // il n'y avait pas de chemin existant
                }

                else if(nouvTemps < dist.get(v)){
                    meilleurTemps = true;
                }

                if(meilleurTemps){
                    dist.put(v,nouvTemps);
                    file.add(new Sommet(v, nouvTemps));
                }


            }
        }

        return -1; // aucun chemin n'est trouvé le temps retourné est négatif

    }
}
