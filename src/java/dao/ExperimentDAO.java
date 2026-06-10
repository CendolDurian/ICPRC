/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import java.util.*;
import model.Experiment;

public class ExperimentDAO {

    public int createExperiment(String title, int compoundId, int studentId) {
        String sql = "INSERT INTO experiments(title, compound_id, student_id, status) VALUES(?,?,?,'DRAFT')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setInt(2, compoundId);
            ps.setInt(3, studentId);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            System.err.println("[ExperimentDAO.createExperiment] " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    public void updateStatus(int expId, String status) {
        String sql = "UPDATE experiments SET status=? WHERE experiment_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, expId);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("[ExperimentDAO.updateStatus] " + e.getMessage());
        }
    }

    public int countByStatus(int studentId, String status) {
        String sql = "SELECT COUNT(*) FROM experiments WHERE student_id=? AND status=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            System.err.println("[ExperimentDAO.countByStatus] " + e.getMessage());
        }
        return 0;
    }

    public List<Experiment> getExperimentsByStudent(int studentId) {
        List<Experiment> list = new ArrayList<>();
        String sql = "SELECT e.*, c.name AS compound_name "
                   + "FROM experiments e "
                   + "LEFT JOIN compounds c ON e.compound_id = c.compound_id "
                   + "WHERE e.student_id=? ORDER BY e.created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            System.err.println("[ExperimentDAO.getByStudent] " + e.getMessage());
        }
        return list;
    }

    // All SUBMITTED experiments — for supervisor review panel
    public List<Experiment> getSubmittedExperiments() {
        List<Experiment> list = new ArrayList<>();
        String sql = "SELECT e.*, c.name AS compound_name, u.name AS student_name "
                   + "FROM experiments e "
                   + "LEFT JOIN compounds c ON e.compound_id = c.compound_id "
                   + "LEFT JOIN users u ON e.student_id = u.user_id "
                   + "WHERE e.status = 'SUBMITTED' ORDER BY e.created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Experiment exp = mapRow(rs);
                exp.setStudentName(rs.getString("student_name"));
                list.add(exp);
            }
        } catch (Exception e) {
            System.err.println("[ExperimentDAO.getSubmitted] " + e.getMessage());
        }
        return list;
    }

    // All experiments — for supervisor overview
    public List<Experiment> getAllExperiments() {
        List<Experiment> list = new ArrayList<>();
        String sql = "SELECT e.*, c.name AS compound_name, u.name AS student_name "
                   + "FROM experiments e "
                   + "LEFT JOIN compounds c ON e.compound_id = c.compound_id "
                   + "LEFT JOIN users u ON e.student_id = u.user_id "
                   + "ORDER BY e.created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Experiment exp = mapRow(rs);
                exp.setStudentName(rs.getString("student_name"));
                list.add(exp);
            }
        } catch (Exception e) {
            System.err.println("[ExperimentDAO.getAll] " + e.getMessage());
        }
        return list;
    }

    // Experiment + its steps for the review detail view
    public Experiment getById(int experimentId) {
        String sql = "SELECT e.*, c.name AS compound_name, u.name AS student_name "
                   + "FROM experiments e "
                   + "LEFT JOIN compounds c ON e.compound_id = c.compound_id "
                   + "LEFT JOIN users u ON e.student_id = u.user_id "
                   + "WHERE e.experiment_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, experimentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Experiment exp = mapRow(rs);
                exp.setStudentName(rs.getString("student_name"));
                return exp;
            }
        } catch (Exception e) {
            System.err.println("[ExperimentDAO.getById] " + e.getMessage());
        }
        return null;
    }

    // Count for supervisor dashboard stats
    public int countByStatusAll(String status) {
        String sql = "SELECT COUNT(*) FROM experiments WHERE status=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            System.err.println("[ExperimentDAO.countAll] " + e.getMessage());
        }
        return 0;
    }

    private Experiment mapRow(ResultSet rs) throws SQLException {
        Experiment e = new Experiment();
        e.setExperimentId(rs.getInt("experiment_id"));
        e.setTitle(rs.getString("title"));
        e.setStatus(rs.getString("status"));
        e.setCompoundId(rs.getInt("compound_id"));
        e.setStudentId(rs.getInt("student_id"));
        e.setCompoundName(rs.getString("compound_name"));
        return e;
    }
}
