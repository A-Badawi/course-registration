// src/main/java/com/university/dao/StudentDAO.java
package com.university.dao;

import com.university.DBConnection;
import java.sql.*;
import java.util.*;

public class StudentDAO {
    public int create(String name, String email) throws SQLException {
        String sql = "INSERT INTO students(name, email) VALUES(?, ?)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public Optional<Integer> findIdByEmail(String email) throws SQLException {
        String sql = "SELECT student_id FROM students WHERE email = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getInt(1)) : Optional.empty();
            }
        }
    }

    public List<String> coursesByStudentEmail(String email) throws SQLException {
        String sql = """
            SELECT c.title
            FROM students s
            JOIN enrollments e ON e.student_id = s.student_id
            JOIN courses c ON c.course_id = e.course_id
            WHERE s.email = ?
            """;
        List<String> out = new ArrayList<>();
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(rs.getString(1));
            }
        }
        return out;
    }

    public int deleteByEmail(String email) throws SQLException {
        String sql = "DELETE FROM students WHERE email = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            return ps.executeUpdate();
        }
    }
}

