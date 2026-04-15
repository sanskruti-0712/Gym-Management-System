package com.gym.controller;

import com.gym.dao.MemberDAO;
import com.gym.dao.PaymentDAO;
import com.gym.model.Member;
import com.gym.model.Payment;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PaymentController {

    @FXML private TableView<Payment>              tblPayments;
    @FXML private TableColumn<Payment, String>    colId, colMember, colAmount, colDate, colMethod, colNotes;
    @FXML private ComboBox<Member>  cmbMember;
    @FXML private ComboBox<String>  cmbMethod;
    @FXML private TextField         txtAmount, txtNotes;
    @FXML private DatePicker        dpDate;
    @FXML private Label             lblRevenue, lblMsg;

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final MemberDAO  memberDAO  = new MemberDAO();
    private ObservableList<Payment> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Columns
        colId.setCellValueFactory(c     -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colMember.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName()));
        colAmount.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("₹%.2f", c.getValue().getAmount())));
        colDate.setCellValueFactory(c   -> new SimpleStringProperty(
                c.getValue().getPaymentDate() != null ? c.getValue().getPaymentDate().toString() : ""));
        colMethod.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaymentMethod()));
        colNotes.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getNotes()));
        tblPayments.setItems(data);

        // ComboBoxes
        cmbMethod.setItems(FXCollections.observableArrayList("Cash", "Card", "UPI", "Bank Transfer"));
        cmbMethod.getSelectionModel().selectFirst();
        dpDate.setValue(LocalDate.now());

        // Load members
        try {
            List<Member> members = memberDAO.getAll();
            cmbMember.setItems(FXCollections.observableArrayList(members));
        } catch (SQLException e) { e.printStackTrace(); }

        loadAll();
        refreshRevenue();
    }

    private void loadAll() {
        try { data.setAll(paymentDAO.getAll()); } catch (SQLException e) { e.printStackTrace(); }
    }

    private void refreshRevenue() {
        try { lblRevenue.setText(String.format("₹%.2f", paymentDAO.getTotalRevenue())); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML public void handleSave() {
        Member m = cmbMember.getValue();
        if (m == null) { lblMsg.setText("⚠ Select a member."); return; }
        String amtStr = txtAmount.getText().trim();
        if (amtStr.isEmpty()) { lblMsg.setText("⚠ Amount is required."); return; }
        double amount;
        try { amount = Double.parseDouble(amtStr); }
        catch (NumberFormatException e) { lblMsg.setText("⚠ Invalid amount."); return; }

        Payment p = new Payment();
        p.setMemberId(m.getId());
        p.setAmount(amount);
        p.setPaymentDate(dpDate.getValue() != null ? dpDate.getValue() : LocalDate.now());
        p.setPaymentMethod(cmbMethod.getValue());
        p.setNotes(txtNotes.getText().trim());

        try {
            paymentDAO.insert(p);
            loadAll();
            refreshRevenue();
            handleClear();
            lblMsg.setText("✔ Payment recorded.");
        } catch (SQLException e) { lblMsg.setText("❌ " + e.getMessage()); e.printStackTrace(); }
    }

    @FXML public void handleDelete() {
        Payment p = tblPayments.getSelectionModel().getSelectedItem();
        if (p == null) { lblMsg.setText("⚠ Select a row first."); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete this payment?", ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        a.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try { paymentDAO.delete(p.getId()); loadAll(); refreshRevenue(); lblMsg.setText("✔ Deleted."); }
                catch (SQLException e) { lblMsg.setText("❌ " + e.getMessage()); }
            }
        });
    }

    @FXML public void handleClear() {
        cmbMember.getSelectionModel().clearSelection();
        txtAmount.clear();
        dpDate.setValue(LocalDate.now());
        cmbMethod.getSelectionModel().selectFirst();
        txtNotes.clear();
        lblMsg.setText("");
    }
}
