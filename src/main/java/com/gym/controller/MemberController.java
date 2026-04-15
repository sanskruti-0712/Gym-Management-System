package com.gym.controller;

import com.gym.dao.MemberDAO;
import com.gym.model.Member;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MemberController {

    @FXML private TableView<Member>              tblMembers;
    @FXML private TableColumn<Member, String>    colId, colName, colPhone, colEmail,
                                                  colGender, colJoin, colStatus;
    @FXML private TextField   txtSearch, txtName, txtEmail, txtPhone, txtAddress;
    @FXML private DatePicker  dpDob;
    @FXML private ComboBox<String> cmbGender, cmbStatus;
    @FXML private Label       lblFormTitle, lblMsg;

    private final MemberDAO dao = new MemberDAO();
    private ObservableList<Member> data = FXCollections.observableArrayList();
    private Member selectedMember = null; // null = Add mode

    // ── Initialize ───────────────────────────────────────────────
    @FXML
    public void initialize() {
        setupColumns();
        cmbGender.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));
        cmbStatus.setItems(FXCollections.observableArrayList("Active", "Inactive"));
        cmbGender.getSelectionModel().selectFirst();
        cmbStatus.getSelectionModel().selectFirst();
        loadAll();

        // Row click → populate form
        tblMembers.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, selected) -> {
                    if (selected != null) populateForm(selected);
                });
    }

    private void setupColumns() {
        colId.setCellValueFactory(c      -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colName.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getName()));
        colPhone.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getPhone()));
        colEmail.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getEmail()));
        colGender.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getGender()));
        colJoin.setCellValueFactory(c    -> new SimpleStringProperty(
                c.getValue().getJoinDate() != null ? c.getValue().getJoinDate().toString() : ""));
        colStatus.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getStatus()));
        tblMembers.setItems(data);
    }

    // ── Table Actions ────────────────────────────────────────────
    @FXML public void loadAll() {
        try {
            data.setAll(dao.getAll());
        } catch (SQLException e) { showError(e); }
    }

    @FXML public void handleSearch() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) { loadAll(); return; }
        try { data.setAll(dao.search(kw)); } catch (SQLException e) { showError(e); }
    }

    @FXML public void handleAdd() {
        selectedMember = null;
        lblFormTitle.setText("Add Member");
        handleClear();
    }

    @FXML public void handleEdit() {
        Member m = tblMembers.getSelectionModel().getSelectedItem();
        if (m == null) { lblMsg.setText("⚠ Select a row first."); return; }
        selectedMember = m;
        lblFormTitle.setText("Edit Member");
        populateForm(m);
    }

    @FXML public void handleDelete() {
        Member m = tblMembers.getSelectionModel().getSelectedItem();
        if (m == null) { lblMsg.setText("⚠ Select a row first."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete member: " + m.getName() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try { dao.delete(m.getId()); loadAll(); lblMsg.setText("✔ Deleted."); }
                catch (SQLException e) { showError(e); }
            }
        });
    }

    // ── Form Actions ─────────────────────────────────────────────
    @FXML public void handleSave() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) { lblMsg.setText("⚠ Name is required."); return; }

        Member m = selectedMember != null ? selectedMember : new Member();
        m.setName(name);
        m.setEmail(txtEmail.getText().trim());
        m.setPhone(txtPhone.getText().trim());
        m.setAddress(txtAddress.getText().trim());
        m.setDob(dpDob.getValue());
        m.setGender(cmbGender.getValue());
        m.setStatus(cmbStatus.getValue());
        if (m.getJoinDate() == null) m.setJoinDate(LocalDate.now());

        try {
            if (selectedMember == null) dao.insert(m);
            else                        dao.update(m);
            loadAll();
            handleClear();
            lblMsg.setText("✔ Saved successfully.");
        } catch (SQLException e) { showError(e); }
    }

    @FXML public void handleClear() {
        selectedMember = null;
        lblFormTitle.setText("Add Member");
        txtName.clear(); txtEmail.clear(); txtPhone.clear(); txtAddress.clear();
        dpDob.setValue(null);
        cmbGender.getSelectionModel().selectFirst();
        cmbStatus.getSelectionModel().selectFirst();
        lblMsg.setText("");
        tblMembers.getSelectionModel().clearSelection();
    }

    // ── Helpers ──────────────────────────────────────────────────
    private void populateForm(Member m) {
        txtName.setText(m.getName());
        txtEmail.setText(m.getEmail() != null ? m.getEmail() : "");
        txtPhone.setText(m.getPhone() != null ? m.getPhone() : "");
        txtAddress.setText(m.getAddress() != null ? m.getAddress() : "");
        dpDob.setValue(m.getDob());
        cmbGender.setValue(m.getGender());
        cmbStatus.setValue(m.getStatus());
    }

    private void showError(Exception e) {
        lblMsg.setText("❌ " + e.getMessage());
        e.printStackTrace();
    }
}
