package com.gym.controller;

import com.gym.db.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;

public class LoginController {

    @FXML private TextField     txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label         lblError;

    @FXML
    public void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Please enter username and password.");
            return;
        }

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT id FROM admins WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Load main shell
                Parent root = FXMLLoader.load(
                        getClass().getResource("/com/gym/main.fxml"));
                Scene scene = new Scene(root, 1150, 720);
                scene.getStylesheets().add(
                        getClass().getResource("/com/gym/styles.css").toExternalForm());
                Stage stage = (Stage) txtUsername.getScene().getWindow();
                stage.setScene(scene);
                stage.setWidth(1150);
                stage.setHeight(720);
                stage.centerOnScreen();
            } else {
                lblError.setText("❌ Invalid username or password.");
            }
        } catch (SQLException | IOException e) {
            lblError.setText("❌ DB Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
