package models;

public abstract class Employe {

    protected int id;
    protected String nom;
    protected int age;
    protected String dateEntree;

    public Employe(int id, String nom, int age, String dateEntree) {
        this.id = id;
        this.nom = nom;
        this.age = age;
        this.dateEntree = dateEntree;
    }

    public Employe(String nom, int age, String dateEntree) {
        this.nom = nom;
        this.age = age;
        this.dateEntree = dateEntree;
    }

    // Méthode abstraite
    public abstract double calculerSalaire();

    // Méthode demandée par l’énoncé
    public String getNom() {
        return nom;
    }

    // Getters
    public int getId() { return id; }
    public int getAge() { return age; }
    public String getDateEntree() { return dateEntree; }
}
