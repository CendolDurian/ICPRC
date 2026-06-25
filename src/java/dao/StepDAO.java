/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import java.util.*;
import model.ExperimentStep;
import model.StepImage;

public class StepDAO {

    public int addStep(int experimentId, String desc, int stepNo) {
        String sql = "INSERT INTO experiment_steps(experiment_id, step_no, description) VALUES(?,?,?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, experimentId);
            ps.setInt(2, stepNo);
            ps.setString(3, desc);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            System.err.println("[StepDAO.addStep] " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    // Delete all steps for an experiment (cascades to step_images via FK)
    public void deleteByExperimentId(int experimentId) {
        String sql = "DELETE FROM experiment_steps WHERE experiment_id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, experimentId);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("[StepDAO.deleteByExpId] " + e.getMessage());
        }
    }

    public List<ExperimentStep> getStepsWithImages(int experimentId) {
        List<ExperimentStep> steps = new ArrayList<>();
        String stepSql = "SELECT step_id, experiment_id, step_no, description "
                + "FROM experiment_steps WHERE experiment_id=? ORDER BY step_no";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(stepSql)) {
            ps.setInt(1, experimentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ExperimentStep s = new ExperimentStep();
                s.setStepId(rs.getInt("step_id"));
                s.setExperimentId(rs.getInt("experiment_id"));
                s.setStepNo(rs.getInt("step_no"));
                s.setDescription(rs.getString("description"));
                steps.add(s);
            }
        } catch (Exception e) {
            System.err.println("[StepDAO.getSteps] " + e.getMessage());
            e.printStackTrace();
        }

        String imgSql = "SELECT image_id, step_id, file_name, file_path "
                + "FROM step_images WHERE step_id=? ORDER BY image_id";
        for (ExperimentStep step : steps) {
            try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(imgSql)) {
                ps.setInt(1, step.getStepId());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    StepImage img = new StepImage();
                    img.setImageId(rs.getInt("image_id"));
                    img.setStepId(rs.getInt("step_id"));
                    img.setFileName(rs.getString("file_name"));
                    img.setFilePath(rs.getString("file_path"));
                    step.getImages().add(img);
                }
            } catch (Exception e) {
                System.err.println("[StepDAO.getImages step " + step.getStepId() + "] " + e.getMessage());
            }
        }
        return steps;
    }
}
