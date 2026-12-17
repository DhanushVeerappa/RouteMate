package com.routemate.dao;

import com.routemate.exception.DatabaseOperationException;
import com.routemate.model.Report;
import com.routemate.model.Review;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDAO {

    public void saveReview(Review review) {
        String sql = "INSERT INTO reviews (booking_id, rating, comments) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, review.getBookingId());
            ps.setInt(2, review.getRating());
            ps.setString(3, review.getComments());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Could not save review (may already exist for this booking).", e);
        }
    }

    public void saveReport(int reporterId, int reportedUserId, String reason) {
        String sql = "INSERT INTO reports (reporter_id, reported_user_id, reason, status) VALUES (?, ?, ?, 'OPEN')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reporterId);
            ps.setInt(2, reportedUserId);
            ps.setString(3, reason);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Could not submit report.", e);
        }
    }

    public List<Report> findAllReports() {
        List<Report> list = new ArrayList<>();
        String sql = "SELECT rp.*, s1.name AS reporter_name, s2.name AS reported_name " +
                     "FROM reports rp " +
                     "JOIN students s1 ON rp.reporter_id = s1.student_id " +
                     "JOIN students s2 ON rp.reported_user_id = s2.student_id " +
                     "ORDER BY rp.report_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Report(
                        rs.getInt("report_id"),
                        rs.getInt("reporter_id"),
                        rs.getString("reporter_name"),
                        rs.getInt("reported_user_id"),
                        rs.getString("reported_name"),
                        rs.getString("reason"),
                        rs.getString("status")
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error loading reports.", e);
        }
    }

    public void resolveReport(int reportId) {
        String sql = "UPDATE reports SET status = 'RESOLVED' WHERE report_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reportId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error resolving report.", e);
        }
    }
}
