/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import java.util.*;
import model.Characterization;

public class SupervisorDAO {

    // ── Dashboard stats ──────────────────────────────────────────────────────

    public int countTotalStudents() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public int countTotalCompounds() {
        String sql = "SELECT COUNT(*) FROM compounds";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    // ── Characterization review ──────────────────────────────────────────────

    // All characterizations with joined student + compound + experiment info
    public List<Characterization> getAllCharacterizations(String statusFilter) {
        List<Characterization> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT ch.*, e.title AS exp_title, cp.name AS compound_name, u.name AS student_name "
          + "FROM characterizations ch "
          + "JOIN experiments e ON ch.experiment_id = e.experiment_id "
          + "JOIN compounds cp  ON ch.compound_id   = cp.compound_id "
          + "JOIN users u       ON e.student_id      = u.user_id "
        );
        if (statusFilter != null && !statusFilter.isEmpty() && !statusFilter.equals("ALL")) {
            sql.append("WHERE ch.status = ? ");
        }
        sql.append("ORDER BY ch.uploaded_at DESC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (statusFilter != null && !statusFilter.isEmpty() && !statusFilter.equals("ALL")) {
                ps.setString(1, statusFilter);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Characterization ch = new Characterization();
                ch.setCharacterizationId(rs.getInt("characterization_id"));
                ch.setExperimentId(rs.getInt("experiment_id"));
                ch.setCompoundId(rs.getInt("compound_id"));
                ch.setType(rs.getString("type"));
                ch.setFileName(rs.getString("file_name"));
                ch.setFilePath(rs.getString("file_path"));
                ch.setStatus(rs.getString("status"));
                ch.setUploadedAt(rs.getString("uploaded_at"));
                ch.setExperimentTitle(rs.getString("exp_title"));
                ch.setCompoundName(rs.getString("compound_name"));
                ch.setStudentName(rs.getString("student_name"));
                list.add(ch);
            }
        } catch (Exception e) {
            System.err.println("[SupervisorDAO.getAllChar] " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public Characterization getCharacterizationById(int charId) {
        String sql =
            "SELECT ch.*, e.title AS exp_title, cp.name AS compound_name, u.name AS student_name "
          + "FROM characterizations ch "
          + "JOIN experiments e ON ch.experiment_id = e.experiment_id "
          + "JOIN compounds cp  ON ch.compound_id   = cp.compound_id "
          + "JOIN users u       ON e.student_id      = u.user_id "
          + "WHERE ch.characterization_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, charId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Characterization ch = new Characterization();
                ch.setCharacterizationId(rs.getInt("characterization_id"));
                ch.setExperimentId(rs.getInt("experiment_id"));
                ch.setCompoundId(rs.getInt("compound_id"));
                ch.setType(rs.getString("type"));
                ch.setFileName(rs.getString("file_name"));
                ch.setFilePath(rs.getString("file_path"));
                ch.setStatus(rs.getString("status"));
                ch.setUploadedAt(rs.getString("uploaded_at"));
                ch.setExperimentTitle(rs.getString("exp_title"));
                ch.setCompoundName(rs.getString("compound_name"));
                ch.setStudentName(rs.getString("student_name"));
                return ch;
            }
        } catch (Exception e) {
            System.err.println("[SupervisorDAO.getCharacterizationById] " + e.getMessage());
        }
        return null;
    }

    // Update characterization status: APPROVED or REJECTED
    public boolean updateCharStatus(int charId, String status) {
        String sql = "UPDATE characterizations SET status=? WHERE characterization_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, charId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("[SupervisorDAO.updateCharStatus] " + e.getMessage());
        }
        return false;
    }

    // Add a comment on a step or characterization
    public boolean addComment(int supervisorId, String targetType, Integer stepId,
                              Integer charId, String commentText) {
        String sql = "INSERT INTO comments(supervisor_id, target_type, step_id, "
                   + "characterization_id, comment_text) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, supervisorId);
            ps.setString(2, targetType);
            if (stepId != null) ps.setInt(3, stepId); else ps.setNull(3, Types.INTEGER);
            if (charId != null) ps.setInt(4, charId); else ps.setNull(4, Types.INTEGER);
            ps.setString(5, commentText);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("[SupervisorDAO.addComment] " + e.getMessage());
        }
        return false;
    }

    // Progress monitoring: per-student summary
    public List<Map<String, Object>> getStudentProgress() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql =
            "SELECT u.user_id, u.name, s.matric_no, " +
            "  (SELECT COUNT(*) FROM compounds   WHERE student_id = u.user_id) AS total_compounds, " +
            "  (SELECT COUNT(*) FROM experiments WHERE student_id = u.user_id) AS total_experiments, " +
            "  (SELECT COUNT(*) FROM experiments WHERE student_id = u.user_id AND status='APPROVED') AS approved_exp, " +
            "  (SELECT COUNT(*) FROM experiments WHERE student_id = u.user_id AND status='SUBMITTED') AS pending_exp, " +
            "  (SELECT COUNT(*) FROM characterizations ch " +
            "     JOIN experiments e ON ch.experiment_id = e.experiment_id " +
            "     WHERE e.student_id = u.user_id) AS total_char " +
            "FROM users u JOIN students s ON u.user_id = s.student_id " +
            "WHERE u.role = 'STUDENT' ORDER BY u.name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("userId",          rs.getInt("user_id"));
                row.put("name",            rs.getString("name"));
                row.put("matricNo",        rs.getString("matric_no"));
                row.put("totalCompounds",  rs.getInt("total_compounds"));
                row.put("totalExp",        rs.getInt("total_experiments"));
                row.put("approvedExp",     rs.getInt("approved_exp"));
                row.put("pendingExp",      rs.getInt("pending_exp"));
                row.put("totalChar",       rs.getInt("total_char"));
                list.add(row);
            }
        } catch (Exception e) {
            System.err.println("[SupervisorDAO.getProgress] " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // Publish an approved characterization to repository
    public boolean publishToRepository(int experimentId, int charId, int supervisorId) {
        String sql = "INSERT INTO repository_records(experiment_id, characterization_id, "
                   + "visibility, published_by) VALUES(?,?,'INTERNAL',?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, experimentId);
            ps.setInt(2, charId);
            ps.setInt(3, supervisorId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("[SupervisorDAO.publish] " + e.getMessage());
        }
        return false;
    }
}
