package com.gym.controller;

import com.gym.dao.TrainerDAO;
import com.gym.model.Trainer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

public class TrainerController {

    @FXML private TableView<Trainer>              tblTrainers;
    @FXML private TableColumn<Trainer, String>    colId, colName, colSpec, colPhone, colEmail, colSalary;
    @FXML private TextField   txtName, txtEmail, txtPhone, txtSpec, txtSalary;
    @FXML private Label       lblFormTitle, lblMsg;

    private final TrainerDAO dao = new TrainerDAO();
    private ObservableList<Trainer> data = FXCollections.observableArrayList();
    private Trainer selected = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c     -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colName.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getName()));
        colSpec.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getSpecialization()));
        colPhone.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getPhone()));
        colEmail.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getEmail()));
        colSalary.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("₹%.2f", c.getValue().getSalary())));
        tblTrainers.setItems(data);
        loadAll();

        tblTrainers.getSelectionModel().selectedItemProperty().addListener(
                (obs, o, t) -> { if (t != null) populateForm(t); });
    }

    private void loadAll() {
        try { data.setAll(dao.getAll()); } catch (SQLException e) { showError(e); }
    }

    @FXML public void handleAdd() {
        selected = null; lblFormTitle.setText("Add Trainer"); handleClear();
    }

    @FXML public void handleEdit() {
        Trainer t = tblTrainers.getSelectionModel().getSelectedItem();
        if (t == null) { lblMsg.setText("⚠ Select a row first."); return; }
        selected = t; lblFormTitle.setText("Edit Trainer"); populateForm(t);
    }

    @FXML public void handleDelete() {
        Trainer t = tblTrainers.getSelectionModel().getSelectedItem();
        if (t == null) { lblMsg.setText("⚠ Select a row first."); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete trainer: " + t.getName() + "?", ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        a.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try { dao.delete(t.getId()); loadAll(); lblMsg.setText("✔ Deleted."); }
                catch (SQLException e) { showError(e); }
            }
        });
    }

    @FXML public void handleSave() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) { lblMsg.setText("⚠ Name is required."); return; }

        Trainer t = selected != null ? selected : new Trainer();
        t.setName(name);
        t.setEmail(txtEmail.getText().trim());
        t.setPhone(txtPhone.getText().trim());
        t.setSpecialization(txtSpec.getText().trim());
        try {
            t.setSalary(txtSalary.getText().trim().isEmpty() ? 0
                    : Double.parseDouble(txtSalary.getText().trim()));
        } catch (NumberFormatException e) { lblMsg.setText("⚠ Invalid salary."); return; }

        try {
            if (selected == null) dao.insert(t); else dao.update(t);
            loadAll(); handleClear(); lblMsg.setText("✔ Saved successfully.");
        } catch (SQLException e) { showError(e); }
    }

    @FXML public void handleClear() {
        selected = null; lblFormTitle.setText("Add Trainer");
        txtName.clear(); txtEmail.clear(); txtPhone.clear();
        txtSpec.clear(); txtSalary.clear(); lblMsg.setText("");
        tblTrainers.getSelectionModel().clearSelection();
    }

    private void populateForm(Trainer t) {
        txtName.setText(t.getName());
        txtEmail.setText(t.getEmail() != null ? t.getEmail() : "");
        txtPhone.setText(t.getPhone() != null ? t.getPhone() : "");
        txtSpec.setText(t.getSpecialization() != null ? t.getSpecialization() : "");
        txtSalary.setText(String.valueOf(t.getSalary()));
    }

    private void showError(Exception e) { lblMsg.setText("❌ " + e.getMessage()); e.printStackTrace(); }
}
