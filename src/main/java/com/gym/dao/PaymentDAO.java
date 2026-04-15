package com.gym.dao;

import com.gym.db.DBConnection;
import com.gym.model.Payment;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    public List<Payment> getAll() throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, m.name AS member_name FROM payments p " +
                     "JOIN members m ON p.member_id = m.id ORDER BY p.payment_date DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void insert(Payment p) throws SQLException {
        String sql = "INSERT INTO payments (member_id,amount,payment_date,payment_method,notes) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, p.getMemberId());
            ps.setDouble(2, p.getAmount());
            ps.setDate(3, p.getPaymentDate() != null ? Date.valueOf(p.getPaymentDate()) : Date.valueOf(LocalDate.now()));
            ps.setString(4, p.getPaymentMethod());
            ps.setString(5, p.getNotes());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM payments WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT IFNULL(SUM(amount), 0) FROM payments";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    private Payment map(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setMemberId(rs.getInt("member_id"));
        p.setMemberName(rs.getString("member_name"));
        p.setAmount(rs.getDouble("amount"));
        Date pd = rs.getDate("payment_date");
        if (pd != null) p.setPaymentDate(pd.toLocalDate());
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setNotes(rs.getString("notes"));
        return p;
    }
}
