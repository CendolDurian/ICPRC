/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import java.util.*;
import model.Compound;

public class CompoundDAO {

    // Get all compounds for this student
    public List<Compound> getAllCompounds(int studentId) {
        List<Compound> list = new ArrayList<>();
        String sql = "SELECT compound_id, name, formula, molecular_weight, physical_state "
                + "FROM compounds WHERE student_id = ? ORDER BY created_at DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Compound c = new Compound();
                c.setCompoundId(rs.getInt("compound_id"));
                c.setName(rs.getString("name"));
                c.setFormula(rs.getString("formula"));
                c.setMolecularWeight(rs.getDouble("molecular_weight"));
                c.setPhysicalState(rs.getString("physical_state"));
                list.add(c);
            }
        } catch (Exception e) {
            System.err.println("[CompoundDAO.getAllCompounds] ERROR: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // Insert compound — returns generated id, or -1 on failure
    public int insertCompound(Compound c, int studentId) {
        String sql = "INSERT INTO compounds (student_id, name, formula, molecular_weight, physical_state) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, studentId);
            ps.setString(2, c.getName());
            ps.setString(3, c.getFormula());
            ps.setDouble(4, c.getMolecularWeight());
            ps.setString(5, c.getPhysicalState());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }

        } catch (Exception e) {
            System.err.println("[CompoundDAO.insertCompound] ERROR: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    // Count for dashboard
    public int countCompounds(int studentId) {
        String sql = "SELECT COUNT(*) FROM compounds WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            System.err.println("[CompoundDAO.countCompounds] ERROR: " + e.getMessage());
        }
        return 0;
    }

    // Delete (only student's own compound)
    public boolean deleteCompound(int compoundId, int studentId) {
        String sql = "DELETE FROM compounds WHERE compound_id = ? AND student_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, compoundId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("[CompoundDAO.deleteCompound] ERROR: " + e.getMessage());
        }
        return false;
    }
}
