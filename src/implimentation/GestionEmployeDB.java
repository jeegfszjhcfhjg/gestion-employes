package implementation;

import connection.DBConnection;
import models.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestionEmployeDB {
    // Ajouter un employé
    public static void addEmployee(Employe e, String type, double valeur, boolean risque) {
        String sql = "INSERT INTO Employe(nom, age, date_entree, type_employe, valeur, salaire, a_risque) VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setInt(2, e.getAge());
            ps.setString(3, e.getDateEntree());
            ps.setString(4, type);
            ps.setDouble(5, valeur);
            ps.setDouble(6, e.calculerSalaire());
            ps.setBoolean(7, risque);
            ps.executeUpdate();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    // Lire tous les employés
    public static List<Employe> getAllEmployees() {
        List<Employe> list = new ArrayList<>();
        String sql = "SELECT * FROM Employe";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(createEmploye(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Factory pour créer un employé depuis la DB
    private static Employe createEmploye(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nom = rs.getString("nom");
        int age = rs.getInt("age");
        String date = rs.getString("date_entree");
        String type = rs.getString("type_employe");
        double valeur = rs.getDouble("valeur");
        boolean risque = rs.getBoolean("a_risque");

        return switch (type) {
            case "VENDEUR" -> new Vendeur(id, nom, age, date, valeur);
            case "REPRESENTANT" -> new Representant(id, nom, age, date, valeur);
            case "PRODUCTEUR" -> risque ? new ProdARisque(id, nom, age, date, (int) valeur)
                    : new Producteur(id, nom, age, date, (int) valeur);
            case "MANUTENTIONNAIRE" -> risque ? new ManutARisque(id, nom, age, date, (int) valeur)
                    : new Manutentionnaire(id, nom, age, date, (int) valeur);
            default -> throw new IllegalArgumentException("Type inconnu");
        };
    }

    // Calcul salaire moyen
    public static double getAverageSalary() {
        String sql = "SELECT AVG(salaire) AS moy FROM Employe";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble("moy");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Supprimer un employé
    public static void deleteEmployee(int id) {
        String sql = "DELETE FROM Employe WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Modifier un employé
    public static void updateEmployee(int id, String nom, int age, String dateEntree, double valeur, boolean risque) {
        try {
            String typeSql = "SELECT type_employe FROM Employe WHERE id=?";
            String type;
            try (PreparedStatement psType = DBConnection.getConnection().prepareStatement(typeSql)) {
                psType.setInt(1, id);
                ResultSet rs = psType.executeQuery();
                if (!rs.next()) return;
                type = rs.getString("type_employe");
            }

            Employe temp;
            switch (type) {
                case "VENDEUR" -> temp = new Vendeur(id, nom, age, dateEntree, valeur);
                case "REPRESENTANT" -> temp = new Representant(id, nom, age, dateEntree, valeur);
                case "PRODUCTEUR" -> temp = risque ? new ProdARisque(id, nom, age, dateEntree, (int) valeur)
                        : new Producteur(id, nom, age, dateEntree, (int) valeur);
                case "MANUTENTIONNAIRE" -> temp = risque ? new ManutARisque(id, nom, age, dateEntree, (int) valeur)
                        : new Manutentionnaire(id, nom, age, dateEntree, (int) valeur);
                default -> throw new IllegalArgumentException("Type inconnu");
            }

            double salaire = temp.calculerSalaire();
            String sqlUpdate = "UPDATE Employe SET nom=?, age=?, date_entree=?, valeur=?, salaire=?, a_risque=? WHERE id=?";
            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sqlUpdate)) {
                ps.setString(1, nom);
                ps.setInt(2, age);
                ps.setString(3, dateEntree);
                ps.setDouble(4, valeur);
                ps.setDouble(5, salaire);
                ps.setBoolean(6, risque);
                ps.setInt(7, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
