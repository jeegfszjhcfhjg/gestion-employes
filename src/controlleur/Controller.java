package controlleur;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import models.*;
import implementation.GestionEmployeDB;

import java.time.LocalDate;
import java.util.List;

public class Controller {

    @FXML private TextField txtNom;
    @FXML private TextField txtAge;
    @FXML private DatePicker dpDateEntree;
    @FXML private ComboBox<String> cmbType;
    @FXML private TextField txtSalaire;

    @FXML private TableView<Employe> tableEmployes;
    @FXML private TableColumn<Employe, Integer> colId;
    @FXML private TableColumn<Employe, String> colNom;
    @FXML private TableColumn<Employe, Integer> colAge;
    @FXML private TableColumn<Employe, String> colDateEntree;
    @FXML private TableColumn<Employe, Double> colSalaire;

    @FXML private Label lblSalaireMoyen;

    private ObservableList<Employe> employeeList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        cmbType.getItems().addAll(
                "VENDEUR",
                "REPRESENTANT",
                "PRODUCTEUR",
                "MANUTENTIONNAIRE"
        );

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colDateEntree.setCellValueFactory(new PropertyValueFactory<>("dateEntree"));
        colSalaire.setCellValueFactory(param ->
                new SimpleDoubleProperty(param.getValue().calculerSalaire()).asObject()
        );

        tableEmployes.setItems(employeeList);

        // 🔥 AJOUT AUTOMATIQUE SI BASE VIDE
        if (GestionEmployeDB.getAllEmployees().isEmpty()) {
            GestionEmployeDB.addEmployee(
                    new Vendeur("Test", 25, "2023-01-01", 30000),
                    "VENDEUR",
                    30000,
                    false
            );
        }

        afficherAction();
    }


    @FXML
    private void ajouterAction() {
        try {
            String nom = txtNom.getText();
            int age = Integer.parseInt(txtAge.getText());
            LocalDate date = dpDateEntree.getValue();
            String type = cmbType.getValue();
            double valeur = Double.parseDouble(txtSalaire.getText());
            Employe emp;

            switch(type) {
                case "VENDEUR" -> emp = new Vendeur(nom, age, date.toString(), valeur);
                case "REPRESENTANT" -> emp = new Representant(nom, age, date.toString(), valeur);
                case "PRODUCTEUR" -> emp = new Producteur(nom, age, date.toString(), (int)valeur);
                case "MANUTENTIONNAIRE" -> emp = new Manutentionnaire(nom, age, date.toString(), (int)valeur);
                default -> throw new IllegalArgumentException("Type invalide !");
            }

            GestionEmployeDB.addEmployee(emp, type, valeur, false);
            afficherAction();
            clearFields();
        } catch (Exception e) { showAlert("Erreur", e.getMessage()); }
    }

    @FXML
    private void modifierAction() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Modifier un employé");
        dialog.setHeaderText("Entrez l'ID de l'employé à modifier:");
        dialog.setContentText("ID:");
        dialog.showAndWait().ifPresent(idStr -> {
            try {
                int id = Integer.parseInt(idStr);
                String nom = txtNom.getText();
                int age = Integer.parseInt(txtAge.getText());
                LocalDate date = dpDateEntree.getValue();
                double valeur = Double.parseDouble(txtSalaire.getText());
                GestionEmployeDB.updateEmployee(id, nom, age, date.toString(), valeur, false);
                afficherAction();
                clearFields();
            } catch (Exception e) { showAlert("Erreur", e.getMessage()); }
        });
    }

    @FXML
    private void supprimerAction() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Supprimer un employé");
        dialog.setHeaderText("Entrez l'ID de l'employé à supprimer:");
        dialog.setContentText("ID:");
        dialog.showAndWait().ifPresent(idStr -> {
            try {
                int id = Integer.parseInt(idStr);
                GestionEmployeDB.deleteEmployee(id);
                afficherAction();
            } catch (Exception e) { showAlert("Erreur", e.getMessage()); }
        });
    }

    @FXML
    private void afficherAction() {
        List<Employe> list = GestionEmployeDB.getAllEmployees();
        employeeList.setAll(list);
    }
    @FXML
    private void salaireMoyenAction() {
        double avg = GestionEmployeDB.getAverageSalary();
        lblSalaireMoyen.setText(String.format("Salaire moyen : %.2f Dhs", avg));
    }

    private void clearFields() {
        txtNom.clear();
        txtAge.clear();
        dpDateEntree.setValue(null);
        txtSalaire.clear();
        cmbType.setValue(null);
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
