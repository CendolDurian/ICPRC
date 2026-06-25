/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import java.util.*;
import model.Characterization;
import model.Experiment;

/**
 * CharacterizationDAO — icprc_new.characterizations table.
 *
 * Schema: characterization_id INT PK AUTO_INCREMENT experiment_id INT FK →
 * experiments compound_id INT FK → compounds type
 * ENUM('FTIR','UVVIS','MELTING_POINT') file_name VARCHAR(255) file_path
 * VARCHAR(500) status ENUM('SUBMITTED','APPROVED','REJECTED') DEFAULT
 * 'SUBMITTED' uploaded_at DATETIME DEFAULT current_timestamp()
 *
 * IMPORTANT: Characterization can only be uploaded for APPROVED experiments.
 */
public class CharacterizationDAO {

    // Get all characterizations for this student (joined with experiments + compounds)
    public List<Characterization> getByStudent(int studentId) {
        List<Characterization> list = new ArrayList<>();
        String sql = "SELECT c.*, e.title AS exp_title, cp.name AS compound_name "
                + "FROM characterizations c "
                + "JOIN experiments e ON c.experiment_id = e.experiment_id "
                + "JOIN compounds cp ON c.compound_id = cp.compound_id "
                + "WHERE e.student_id = ? "
                + "ORDER BY c.uploaded_at DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Characterization ch = mapRow(rs);
                ch.setExperimentTitle(rs.getString("exp_title"));
                ch.setCompoundName(rs.getString("compound_name"));
                list.add(ch);
            }
        } catch (Exception e) {
            System.err.println("[CharacterizationDAO.getByStudent] " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // Get only APPROVED experiments for this student (for the upload form dropdown)
    public List<Experiment> getApprovedExperiments(int studentId) {
        List<Experiment> list = new ArrayList<>();
        String sql = "SELECT experiment_id, title, compound_id FROM experiments "
                + "WHERE student_id = ? AND status = 'APPROVED' ORDER BY title";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Experiment e = new Experiment();
                e.setExperimentId(rs.getInt("experiment_id"));
                e.setTitle(rs.getString("title"));
                e.setCompoundId(rs.getInt("compound_id"));
                list.add(e);
            }
        } catch (Exception e) {
            System.err.println("[CharacterizationDAO.getApprovedExperiments] " + e.getMessage());
        }
        return list;
    }

    // Insert a new characterization record (file already saved to disk)
    public int insert(Characterization ch) {
        String sql = "INSERT INTO characterizations "
                + "(experiment_id, compound_id, type, file_name, file_path, status) "
                + "VALUES (?, ?, ?, ?, ?, 'SUBMITTED')";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ch.getExperimentId());
            ps.setInt(2, ch.getCompoundId());
            ps.setString(3, ch.getType());
            ps.setString(4, ch.getFileName());
            ps.setString(5, ch.getFilePath());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (Exception e) {
            System.err.println("[CharacterizationDAO.insert] " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    // Count all characterizations for this student (for dashboard card)
    public int countByStudent(int studentId) {
        String sql = "SELECT COUNT(*) FROM characterizations c "
                + "JOIN experiments e ON c.experiment_id = e.experiment_id "
                + "WHERE e.student_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            System.err.println("[CharacterizationDAO.countByStudent] " + e.getMessage());
        }
        return 0;
    }

    // Look up the compound_id of an experiment (needed for insert)
    public int getCompoundIdForExperiment(int experimentId) {
        String sql = "SELECT compound_id FROM experiments WHERE experiment_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, experimentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("compound_id");
            }
        } catch (Exception e) {
            System.err.println("[CharacterizationDAO.getCompoundId] " + e.getMessage());
        }
        return -1;
    }

    private Characterization mapRow(ResultSet rs) throws SQLException {
        Characterization ch = new Characterization();
        ch.setCharacterizationId(rs.getInt("characterization_id"));
        ch.setExperimentId(rs.getInt("experiment_id"));
        ch.setCompoundId(rs.getInt("compound_id"));
        ch.setType(rs.getString("type"));
        ch.setFileName(rs.getString("file_name"));
        ch.setFilePath(rs.getString("file_path"));
        ch.setStatus(rs.getString("status"));
        ch.setUploadedAt(rs.getString("uploaded_at"));
        return ch;
    }
}
