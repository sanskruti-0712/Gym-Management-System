package com.gym.dao;

import com.gym.db.DBConnection;
import com.gym.model.Attendance;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public void markAttendance(int memberId) throws SQLException {
        String sql = "INSERT INTO attendance (member_id, check_in) VALUES (?, NOW())";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.executeUpdate();
        }
    }

    public void markCheckOut(int memberId) throws SQLException {
        String sql = "UPDATE attendance SET check_out = NOW() WHERE member_id = ? AND DATE(check_in) = CURDATE() AND check_out IS NULL ORDER BY check_in DESC LIMIT 1";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.executeUpdate();
        }
    }

    public List<Attendance> getAll() throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.id, a.member_id, m.name AS member_name, a.check_in, a.check_out " +
                     "FROM attendance a JOIN members m ON a.member_id = m.id " +
                     "ORDER BY a.check_in DESC LIMIT 200";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Attendance att = new Attendance();
                att.setId(rs.getInt("id"));
                att.setMemberId(rs.getInt("member_id"));
                att.setMemberName(rs.getString("member_name"));
                Timestamp ts = rs.getTimestamp("check_in");
                if (ts != null) att.setCheckIn(ts.toLocalDateTime());
                Timestamp tso = rs.getTimestamp("check_out");
                if (tso != null) att.setCheckOut(tso.toLocalDateTime());
                list.add(att);
            }
        }
        return list;
    }

    public List<Attendance> getByDate(LocalDate date) throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.id, a.member_id, m.name AS member_name, a.check_in, a.check_out " +
                     "FROM attendance a JOIN members m ON a.member_id = m.id " +
                     "WHERE DATE(a.check_in) = ? ORDER BY a.check_in DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Attendance att = new Attendance();
                att.setId(rs.getInt("id"));
                att.setMemberId(rs.getInt("member_id"));
                att.setMemberName(rs.getString("member_name"));
                Timestamp ts = rs.getTimestamp("check_in");
                if (ts != null) att.setCheckIn(ts.toLocalDateTime());
                Timestamp tso = rs.getTimestamp("check_out");
                if (tso != null) att.setCheckOut(tso.toLocalDateTime());
                list.add(att);
            }
        }
        return list;
    }

    public int countToday() throws SQLException {
        String sql = "SELECT COUNT(*) FROM attendance WHERE DATE(check_in) = CURDATE()";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean alreadyCheckedIn(int memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM attendance WHERE member_id=? AND DATE(check_in)=CURDATE() AND check_out IS NULL";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
}
