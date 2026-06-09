/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 *
 * @author danis
 */
public class ImageDAO {

    public void addImage(int stepId, String fileName, String filePath) {
        String sql = "INSERT INTO step_images(step_id, file_name, file_path) VALUES(?,?,?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, stepId);
            ps.setString(2, fileName);
            ps.setString(3, filePath);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("[ImageDAO.addImage] " + e.getMessage());
            e.printStackTrace();
        }
    }
}
