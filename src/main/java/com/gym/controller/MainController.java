package com.gym.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class MainController {

    @FXML private StackPane contentArea;
    @FXML private Button btnDashboard, btnMembers, btnTrainers,
                         btnPlans, btnAttendance, btnPayments;

    private List<Button> navButtons;

    @FXML
    public void initialize() {
        navButtons = Arrays.asList(
                btnDashboard, btnMembers, btnTrainers,
                btnPlans, btnAttendance, btnPayments);
        navDashboard(); // default screen
    }

    // ── Load a screen into the content area ─────────────────────
    private void loadScreen(String fxml, Button active) {
        navButtons.forEach(b -> b.getStyleClass().remove("active"));
        if (active != null) active.getStyleClass().add("active");
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/gym/" + fxml));
            contentArea.getChildren().setAll(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ── Nav handlers ─────────────────────────────────────────────
    @FXML public void navDashboard()  { loadScreen("dashboard.fxml",  btnDashboard); }
    @FXML public void navMembers()    { loadScreen("members.fxml",    btnMembers); }
    @FXML public void navTrainers()   { loadScreen("trainers.fxml",   btnTrainers); }
    @FXML public void navPlans()      { loadScreen("plans.fxml",      btnPlans); }
    @FXML public void navAttendance() { loadScreen("attendance.fxml", btnAttendance); }
    @FXML public void navPayments()   { loadScreen("payments.fxml",   btnPayments); }

    // ── Logout ───────────────────────────────────────────────────
    @FXML
    public void handleLogout() {
        try {
            Parent loginRoot = FXMLLoader.load(
                    getClass().getResource("/com/gym/login.fxml"));
            Scene loginScene = new Scene(loginRoot, 900, 600);
            loginScene.getStylesheets().add(
                    getClass().getResource("/com/gym/styles.css").toExternalForm());
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(loginScene);
            stage.setWidth(900);
            stage.setHeight(600);
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
