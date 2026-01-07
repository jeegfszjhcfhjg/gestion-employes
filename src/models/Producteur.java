package models;

public class Producteur extends Employe {

    protected int production;

    public Producteur(int id, String nom, int age, String dateEntree, int production) {
        super(id, nom, age, dateEntree);
        this.production = production;
    }

    public Producteur(String nom, int age, String dateEntree, int production) {
        super(nom, age, dateEntree);
        this.production = production;
    }

    @Override
    public double calculerSalaire() {
        return production * 5;
    }
}
