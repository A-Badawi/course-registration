// CourseDAO.java
package com.university.dao;

import com.university.DBConnection;
import java.sql.*;
import java.util.*;

public class CourseDAO {

    /** Create or reuse existing course (title + department must be UNIQUE). */
    public int createOrGet(String title, String dept) throws SQLException {
        String sql = """
            INSERT INTO courses(title, department) VALUES(?, ?)
            ON DUPLICATE KEY UPDATE course_id = LAST_INSERT_ID(course_id)
            """;
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, dept);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** Optional: explicit fetch by title+dept (if you ever need it). */
    public Optional<Integer> findIdByTitleDept(String title, String dept) throws SQLException {
        String sql = "SELECT course_id FROM courses WHERE title = ? AND department = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, dept);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getInt(1)) : Optional.empty();
            }
        }
    }

    /** LEFT JOIN with distinct students; include course_id so duplicates are visible if any. */
    public record CourseCount(int courseId, String title, int count) {}

    public List<CourseCount> coursesWithCounts() throws SQLException {
        String sql = """
            SELECT c.course_id, c.title, COUNT(DISTINCT e.student_id) AS cnt
            FROM courses c
            LEFT JOIN enrollments e ON e.course_id = c.course_id
            GROUP BY c.course_id, c.title
            ORDER BY cnt DESC, c.course_id
            """;
        List<CourseCount> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new CourseCount(
                        rs.getInt("course_id"),
                        rs.getString("title"),
                        rs.getInt("cnt")));
            }
        }
        return out;
    }
    /** HAVING demo: courses with at least minCount students. */
    public Map<String,Integer> coursesWithMinEnrollment(int minCount) throws SQLException {
        String sql = """
            SELECT c.title, COUNT(e.student_id) AS cnt
            FROM courses c
            LEFT JOIN enrollments e ON e.course_id = c.course_id
            GROUP BY c.course_id, c.title
            HAVING COUNT(e.student_id) >= ?
            """;
        Map<String,Integer> result = new LinkedHashMap<>();
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, minCount);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.put(rs.getString("title"), rs.getInt("cnt"));
            }
        }
        return result;
    }
}
