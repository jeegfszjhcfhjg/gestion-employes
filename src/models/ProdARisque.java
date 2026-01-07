package models;

public class ProdARisque extends Producteur {

    public ProdARisque(int id, String nom, int age, String dateEntree, int production) {
        super(id, nom, age, dateEntree, production);
    }

    @Override
    public double calculerSalaire() {
        return super.calculerSalaire() + 2000;
    }
}
