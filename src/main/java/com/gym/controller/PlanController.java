package com.gym.controller;

import com.gym.dao.PlanDAO;
import com.gym.model.Plan;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

public class PlanController {

    @FXML private TableView<Plan>              tblPlans;
    @FXML private TableColumn<Plan, String>    colId, colName, colDuration, colPrice, colDesc;
    @FXML private TextField  txtName, txtDuration, txtPrice;
    @FXML private TextArea   txtDesc;
    @FXML private Label      lblFormTitle, lblMsg;

    private final PlanDAO dao = new PlanDAO();
    private ObservableList<Plan> data = FXCollections.observableArrayList();
    private Plan selected = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c       -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colName.setCellValueFactory(c     -> new SimpleStringProperty(c.getValue().getName()));
        colDuration.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDurationMonths() + " month(s)"));
        colPrice.setCellValueFactory(c    -> new SimpleStringProperty(
                String.format("₹%.2f", c.getValue().getPrice())));
        colDesc.setCellValueFactory(c     -> new SimpleStringProperty(c.getValue().getDescription()));
        tblPlans.setItems(data);
        loadAll();

        tblPlans.getSelectionModel().selectedItemProperty().addListener(
                (obs, o, p) -> { if (p != null) populateForm(p); });
    }

    private void loadAll() {
        try { data.setAll(dao.getAll()); } catch (SQLException e) { showError(e); }
    }

    @FXML public void handleAdd()    { selected = null; lblFormTitle.setText("Add Plan"); handleClear(); }

    @FXML public void handleEdit() {
        Plan p = tblPlans.getSelectionModel().getSelectedItem();
        if (p == null) { lblMsg.setText("⚠ Select a row first."); return; }
        selected = p; lblFormTitle.setText("Edit Plan"); populateForm(p);
    }

    @FXML public void handleDelete() {
        Plan p = tblPlans.getSelectionModel().getSelectedItem();
        if (p == null) { lblMsg.setText("⚠ Select a row first."); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete plan: " + p.getName() + "?", ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        a.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try { dao.delete(p.getId()); loadAll(); lblMsg.setText("✔ Deleted."); }
                catch (SQLException e) { showError(e); }
            }
        });
    }

    @FXML public void handleSave() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) { lblMsg.setText("⚠ Plan name is required."); return; }
        int duration; double price;
        try {
            duration = Integer.parseInt(txtDuration.getText().trim());
            price    = Double.parseDouble(txtPrice.getText().trim());
        } catch (NumberFormatException e) { lblMsg.setText("⚠ Invalid duration or price."); return; }

        Plan p = selected != null ? selected : new Plan();
        p.setName(name);
        p.setDurationMonths(duration);
        p.setPrice(price);
        p.setDescription(txtDesc != null ? txtDesc.getText().trim() : "");

        try {
            if (selected == null) dao.insert(p); else dao.update(p);
            loadAll(); handleClear(); lblMsg.setText("✔ Saved successfully.");
        } catch (SQLException e) { showError(e); }
    }

    @FXML public void handleClear() {
        selected = null; lblFormTitle.setText("Add Plan");
        txtName.clear(); txtDuration.clear(); txtPrice.clear();
        if (txtDesc != null) txtDesc.clear();
        lblMsg.setText("");
        tblPlans.getSelectionModel().clearSelection();
    }

    private void populateForm(Plan p) {
        txtName.setText(p.getName());
        txtDuration.setText(String.valueOf(p.getDurationMonths()));
        txtPrice.setText(String.valueOf(p.getPrice()));
        if (txtDesc != null) txtDesc.setText(p.getDescription() != null ? p.getDescription() : "");
    }

    private void showError(Exception e) { lblMsg.setText("❌ " + e.getMessage()); e.printStackTrace(); }
}
