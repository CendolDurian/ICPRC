/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 *
 * @author danis
 */
public class StepDAO {

    public int addStep(int experimentId, String desc, int stepNo) {
        int id = 0;
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO experiment_steps(experiment_id, step_no, description) VALUES(?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, experimentId);
            ps.setInt(2, stepNo);
            ps.setString(3, desc);

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                id = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return id;
    }
}
