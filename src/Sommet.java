
public class Sommet implements Comparable<Sommet> { 
    public Case caseCourante; 
    public double temps; //temps pour arriver à la case

    public Sommet(Case caseCourante, double temps) { 
        this.caseCourante = caseCourante; 
        this.temps = temps; 
    }

    @Override
    public int compareTo(Sommet autre) {  //utile parce que dans Disjtra on fait une priorityQueue
        if (this.temps < autre.temps) { 
            return -1;
        }
        if (this.temps > autre.temps) {
            return 1; 
        }
        return 0; 
    }
    
}