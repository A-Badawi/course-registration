package com.university.dao;

import com.university.DBConnection;

import java.sql.*;
import java.util.List;

public class EnrollmentDAO {

    /** Single insert with explicit "check before insert". Returns 1 if inserted, 0 if already exists. */
    public int enrollIfNotExists(int studentId, int courseId) throws SQLException {
        String checkSql = "SELECT 1 FROM enrollments WHERE student_id=? AND course_id=?";
        String insertSql = "INSERT INTO enrollments(student_id, course_id) VALUES(?, ?)";

        try (Connection c = DBConnection.get()) {
            try (PreparedStatement chk = c.prepareStatement(checkSql)) {
                chk.setInt(1, studentId);
                chk.setInt(2, courseId);
                try (ResultSet rs = chk.executeQuery()) {
                    if (rs.next()) return 0; // exists -> skip
                }
            }
            try (PreparedStatement ins = c.prepareStatement(insertSql)) {
                ins.setInt(1, studentId);
                ins.setInt(2, courseId);
                return ins.executeUpdate(); // 1 if inserted
            }
        }
    }

    /** Batch version with checks inside a transaction. Prints inserted vs skipped. */
    public void enrollBatchCheckBeforeInsert(int courseId, List<Integer> studentIds) throws SQLException {
        String checkSql  = "SELECT 1 FROM enrollments WHERE student_id=? AND course_id=?";
        String insertSql = "INSERT INTO enrollments(student_id, course_id) VALUES(?, ?)";

        try (Connection c = DBConnection.get();
             PreparedStatement chk = c.prepareStatement(checkSql);
             PreparedStatement ins = c.prepareStatement(insertSql)) {

            c.setAutoCommit(false);
            int inserted = 0, skipped = 0;

            try {
                for (int sid : studentIds) {
                    chk.setInt(1, sid);
                    chk.setInt(2, courseId);
                    try (ResultSet rs = chk.executeQuery()) {
                        if (rs.next()) { skipped++; continue; }
                    }
                    ins.setInt(1, sid);
                    ins.setInt(2, courseId);
                    inserted += ins.executeUpdate();
                }
                c.commit();
                System.out.println("Batch done. Inserted=" + inserted + ", Skipped=" + skipped);
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}
