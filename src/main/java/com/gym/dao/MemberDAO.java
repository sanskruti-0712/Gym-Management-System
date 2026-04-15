package com.gym.dao;

import com.gym.db.DBConnection;
import com.gym.model.Member;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    public List<Member> getAll() throws SQLException {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT * FROM members ORDER BY id DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Member> search(String keyword) throws SQLException {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT * FROM members WHERE name LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY id DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public int insert(Member m) throws SQLException {
        String sql = "INSERT INTO members (name,email,phone,address,dob,gender,join_date,status) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.setString(4, m.getAddress());
            ps.setObject(5, m.getDob());
            ps.setString(6, m.getGender());
            ps.setObject(7, m.getJoinDate() != null ? m.getJoinDate() : LocalDate.now());
            ps.setString(8, m.getStatus() != null ? m.getStatus() : "Active");
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        }
        return -1;
    }

    public void update(Member m) throws SQLException {
        String sql = "UPDATE members SET name=?,email=?,phone=?,address=?,dob=?,gender=?,join_date=?,status=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.setString(4, m.getAddress());
            ps.setObject(5, m.getDob());
            ps.setString(6, m.getGender());
            ps.setObject(7, m.getJoinDate());
            ps.setString(8, m.getStatus());
            ps.setInt(9, m.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM members WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countAll() throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("SELECT COUNT(*) FROM members");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countActive() throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("SELECT COUNT(*) FROM members WHERE status='Active'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ── Helper ──────────────────────────────────────────────────────
    private Member map(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setId(rs.getInt("id"));
        m.setName(rs.getString("name"));
        m.setEmail(rs.getString("email"));
        m.setPhone(rs.getString("phone"));
        m.setAddress(rs.getString("address"));
        Date dob = rs.getDate("dob");
        if (dob != null) m.setDob(dob.toLocalDate());
        m.setGender(rs.getString("gender"));
        Date joinDate = rs.getDate("join_date");
        if (joinDate != null) m.setJoinDate(joinDate.toLocalDate());
        m.setStatus(rs.getString("status"));
        return m;
    }
}
