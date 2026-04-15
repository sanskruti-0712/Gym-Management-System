package com.gym.controller;

import com.gym.dao.AttendanceDAO;
import com.gym.dao.MemberDAO;
import com.gym.dao.PaymentDAO;
import com.gym.dao.PlanDAO;
import com.gym.dao.TrainerDAO;
import com.gym.model.Member;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.List;

public class DashboardController {

    @FXML private Label lblTotalMembers, lblActiveMembers, lblTotalTrainers,
                        lblTodayAttendance, lblRevenue, lblTotalPlans;

    @FXML private TableView<Member> recentTable;
    @FXML private TableColumn<Member, String> colId, colName, colPhone, colJoinDate, colStatus;

    private final MemberDAO   memberDAO   = new MemberDAO();
    private final TrainerDAO  trainerDAO  = new TrainerDAO();
    private final AttendanceDAO attDAO    = new AttendanceDAO();
    private final PaymentDAO  paymentDAO  = new PaymentDAO();
    private final PlanDAO     planDAO     = new PlanDAO();

    @FXML
    public void initialize() {
        setupTable();
        loadStats();
        loadRecentMembers();
    }

    private void setupTable() {
        colId.setCellValueFactory(c      -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colName.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getName()));
        colPhone.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getPhone()));
        colJoinDate.setCellValueFactory(c-> new SimpleStringProperty(
                c.getValue().getJoinDate() != null ? c.getValue().getJoinDate().toString() : ""));
        colStatus.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getStatus()));
    }

    private void loadStats() {
        try {
            lblTotalMembers.setText(String.valueOf(memberDAO.countAll()));
            lblActiveMembers.setText(String.valueOf(memberDAO.countActive()));
            lblTotalTrainers.setText(String.valueOf(trainerDAO.countAll()));
            lblTodayAttendance.setText(String.valueOf(attDAO.countToday()));
            lblRevenue.setText(String.format("₹%.2f", paymentDAO.getTotalRevenue()));
            lblTotalPlans.setText(String.valueOf(planDAO.countAll()));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadRecentMembers() {
        try {
            List<Member> members = memberDAO.getAll();
            // Show only the last 10
            int limit = Math.min(members.size(), 10);
            recentTable.setItems(FXCollections.observableArrayList(members.subList(0, limit)));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
