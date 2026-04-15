package com.gym.controller;

import com.gym.dao.AttendanceDAO;
import com.gym.dao.MemberDAO;
import com.gym.model.Attendance;
import com.gym.model.Member;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AttendanceController {

    @FXML private TableView<Attendance>              tblAttendance;
    @FXML private TableColumn<Attendance, String>    colId, colMember, colDate, colTime, colCheckOut;
    @FXML private ComboBox<Member>  cmbMember;
    @FXML private DatePicker        dpFilter;
    @FXML private Label             lblTodayCount, lblAttMsg;

    private final AttendanceDAO attDAO    = new AttendanceDAO();
    private final MemberDAO     memberDAO = new MemberDAO();
    private ObservableList<Attendance> data = FXCollections.observableArrayList();

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    @FXML
    public void initialize() {
        // Table columns
        colId.setCellValueFactory(c     -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colMember.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName()));
        colDate.setCellValueFactory(c   -> new SimpleStringProperty(
                c.getValue().getCheckIn() != null ? c.getValue().getCheckIn().format(DATE_FMT) : ""));
        colTime.setCellValueFactory(c   -> new SimpleStringProperty(
                c.getValue().getCheckIn() != null ? c.getValue().getCheckIn().format(TIME_FMT) : ""));
        colCheckOut.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCheckOut() != null ? c.getValue().getCheckOut().format(TIME_FMT) : ""));
        tblAttendance.setItems(data);

        // Load members into combo
        try {
            List<Member> members = memberDAO.getAll();
            cmbMember.setItems(FXCollections.observableArrayList(members));
        } catch (SQLException e) { e.printStackTrace(); }

        loadAll();
        refreshTodayCount();
    }

    @FXML public void loadAll() {
        try { data.setAll(attDAO.getAll()); } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML public void handleFilter() {
        LocalDate date = dpFilter.getValue();
        if (date == null) { loadAll(); return; }
        try { data.setAll(attDAO.getByDate(date)); } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML public void handleMarkAttendance() {
        Member m = cmbMember.getSelectionModel().getSelectedItem();
        if (m == null) { lblAttMsg.setText("⚠ Select a member first."); return; }
        try {
            if (attDAO.alreadyCheckedIn(m.getId())) {
                lblAttMsg.setText("⚠ " + m.getName() + " already checked in today.");
            } else {
                attDAO.markAttendance(m.getId());
                loadAll();
                refreshTodayCount();
                lblAttMsg.setText("✔ " + m.getName() + " checked in!");
            }
        } catch (SQLException e) { lblAttMsg.setText("❌ " + e.getMessage()); }
    }

    @FXML public void handleCheckOut() {
        Member m = cmbMember.getSelectionModel().getSelectedItem();
        if (m == null) { lblAttMsg.setText("⚠ Select a member first."); return; }
        try {
            if (!attDAO.alreadyCheckedIn(m.getId())) {
                lblAttMsg.setText("⚠ " + m.getName() + " has not checked in today.");
            } else {
                attDAO.markCheckOut(m.getId());
                loadAll();
                lblAttMsg.setText("✔ " + m.getName() + " checked out!");
            }
        } catch (SQLException e) { lblAttMsg.setText("❌ " + e.getMessage()); }
    }

    private void refreshTodayCount() {
        try { lblTodayCount.setText(String.valueOf(attDAO.countToday())); }
        catch (SQLException e) { e.printStackTrace(); }
    }
}
