package application;

import models.*;
import implementation.GestionEmployeDB;
import connection.DBConnection;

import java.sql.SQLException;
import java.util.List;

public class TestConsole {
    public static void main(String[] args) {

        try {
            // 1️⃣ Connexion à la base de données
            DBConnection.getConnection();

            // 2️⃣ Création des employés avec id = 0
            Employe e1 = new Vendeur(0, "Aicha", 30, "2020-05-10", 50000);
            Employe e2 = new Representant(0, "Omar", 35, "2019-03-12", 60000);
            Employe e3 = new Producteur(0, "Sara", 28, "2021-01-20", 300);
            Employe e4 = new ManutARisque(0, "Youssef", 40, "2018-06-15", 100);

            // 3️⃣ Insertion dans la base de données
            GestionEmployeDB.addEmployee(e1, "VENDEUR", 50000, false);
            GestionEmployeDB.addEmployee(e2, "REPRESENTANT", 60000, false);
            GestionEmployeDB.addEmployee(e3, "PRODUCTEUR", 300, false);
            GestionEmployeDB.addEmployee(e4, "MANUTENTIONNAIRE", 100, true);

            // 4️⃣ Récupération de tous les employés depuis la base
            List<Employe> list = GestionEmployeDB.getAllEmployees();

            // 5️⃣ Affichage des informations de chaque employé
            for (Employe emp : list) {
                System.out.println(
                        "ID: " + emp.getId() +
                                " | Nom: " + emp.getNom() +
                                " | Age: " + emp.getAge() +
                                " | Date entrée: " + emp.getDateEntree() +
                                " | Salaire: " + emp.calculerSalaire()
                );
            }

        } catch (SQLException ex) {
            System.out.println("Erreur lors de la connexion ou des opérations sur la base : " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
