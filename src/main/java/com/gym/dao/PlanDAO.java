package com.gym.dao;

import com.gym.db.DBConnection;
import com.gym.model.Plan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlanDAO {

    public List<Plan> getAll() throws SQLException {
        List<Plan> list = new ArrayList<>();
        String sql = "SELECT * FROM membership_plans ORDER BY price ASC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void insert(Plan p) throws SQLException {
        String sql = "INSERT INTO membership_plans (name,duration_months,price,description) VALUES (?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt(2, p.getDurationMonths());
            ps.setDouble(3, p.getPrice());
            ps.setString(4, p.getDescription());
            ps.executeUpdate();
        }
    }

    public void update(Plan p) throws SQLException {
        String sql = "UPDATE membership_plans SET name=?,duration_months=?,price=?,description=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt(2, p.getDurationMonths());
            ps.setDouble(3, p.getPrice());
            ps.setString(4, p.getDescription());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM membership_plans WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countAll() throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("SELECT COUNT(*) FROM membership_plans");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Plan map(ResultSet rs) throws SQLException {
        return new Plan(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getInt("duration_months"),
            rs.getDouble("price"),
            rs.getString("description")
        );
    }
}
