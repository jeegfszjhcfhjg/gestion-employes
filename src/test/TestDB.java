package test;

import connection.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class TestDB {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            if (con != null) {
                System.out.println("Connexion à la base de données réussie !");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
