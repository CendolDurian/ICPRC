package dao;

import java.sql.*;
import java.util.*;
import model.RepositoryItem;

public class RepositoryDAO {

    public List<RepositoryItem> getApprovedRecords(int studentId) {
        List<RepositoryItem> list = new ArrayList<>();

        String expSql = "SELECT e.experiment_id, e.title, e.status, e.created_at, c.name AS compound_name "
                + "FROM experiments e "
                + "LEFT JOIN compounds c ON e.compound_id = c.compound_id "
                + "WHERE e.student_id = ? AND e.status = 'APPROVED' "
                + "ORDER BY e.created_at DESC";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(expSql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                RepositoryItem item = new RepositoryItem();
                item.setItemType("EXPERIMENT");
                item.setItemId(rs.getInt("experiment_id"));
                item.setTitle(rs.getString("title"));
                item.setCompoundName(rs.getString("compound_name"));
                item.setDetail("Approved experiment");
                item.setStatus(rs.getString("status"));
                item.setItemDate(formatDate(rs.getString("created_at")));
                list.add(item);
            }
        } catch (Exception e) {
            System.err.println("[RepositoryDAO.getApprovedRecords experiments] " + e.getMessage());
        }

        String charSql = "SELECT c.characterization_id, c.type, c.status, c.uploaded_at, "
                + "c.file_name, c.file_path, e.title AS exp_title, cp.name AS compound_name "
                + "FROM characterizations c "
                + "JOIN experiments e ON c.experiment_id = e.experiment_id "
                + "JOIN compounds cp ON c.compound_id = cp.compound_id "
                + "WHERE e.student_id = ? AND c.status = 'APPROVED' "
                + "ORDER BY c.uploaded_at DESC";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(charSql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                RepositoryItem item = new RepositoryItem();
                item.setItemType("CHARACTERIZATION");
                item.setItemId(rs.getInt("characterization_id"));
                item.setTitle(rs.getString("exp_title"));
                item.setCompoundName(rs.getString("compound_name"));
                item.setDetail(formatCharType(rs.getString("type")));
                item.setStatus(rs.getString("status"));
                item.setItemDate(formatDate(rs.getString("uploaded_at")));
                item.setFileName(rs.getString("file_name"));
                item.setFilePath(rs.getString("file_path"));
                list.add(item);
            }
        } catch (Exception e) {
            System.err.println("[RepositoryDAO.getApprovedRecords characterizations] " + e.getMessage());
        }

        return list;
    }

    public RepositoryItem getCharacterizationForDownload(int charId, int studentId) {
        String sql = "SELECT c.file_name, c.file_path "
                + "FROM characterizations c "
                + "JOIN experiments e ON c.experiment_id = e.experiment_id "
                + "WHERE c.characterization_id = ? AND e.student_id = ? AND c.status = 'APPROVED'";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, charId);
            ps.setInt(2, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                RepositoryItem item = new RepositoryItem();
                item.setItemId(charId);
                item.setFileName(rs.getString("file_name"));
                item.setFilePath(rs.getString("file_path"));
                return item;
            }
        } catch (Exception e) {
            System.err.println("[RepositoryDAO.getCharacterizationForDownload] " + e.getMessage());
        }
        return null;
    }

    private String formatCharType(String type) {
        if (type == null) {
            return "Characterization";
        }
        if ("UVVIS".equals(type)) {
            return "UV-Vis";
        }
        if ("MELTING_POINT".equals(type)) {
            return "Melting Point";
        }
        return type;
    }

    private String formatDate(String raw) {
        if (raw == null) {
            return "—";
        }
        return raw.length() >= 10 ? raw.substring(0, 10) : raw;
    }
}
