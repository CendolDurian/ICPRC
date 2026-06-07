/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.CharacterizationDAO;
import dao.CompoundDAO;
import dao.ExperimentDAO;
import java.io.IOException;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import model.Characterization;
import model.Compound;
import model.Experiment;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        int studentId = (Integer) session.getAttribute("userId");

        CompoundDAO cdao = new CompoundDAO();
        ExperimentDAO edao = new ExperimentDAO();
        CharacterizationDAO chdao = new CharacterizationDAO();

        request.setAttribute("totalCompounds", cdao.countCompounds(studentId));
        request.setAttribute("pendingExp", edao.countByStatus(studentId, "DRAFT"));
        request.setAttribute("approved", edao.countByStatus(studentId, "APPROVED"));
        request.setAttribute("totalChar", chdao.countByStudent(studentId));
        request.setAttribute("activities", buildRecentActivity(studentId, cdao, edao, chdao));

        request.getRequestDispatcher("studentDashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    private List<Map<String, String>> buildRecentActivity(int studentId,
            CompoundDAO cdao, ExperimentDAO edao, CharacterizationDAO chdao) {

        List<Map<String, String>> activities = new ArrayList<>();

        List<Compound> compounds = cdao.getAllCompounds(studentId);
        int compoundLimit = Math.min(3, compounds.size());
        for (int i = 0; i < compoundLimit; i++) {
            Compound c = compounds.get(i);
            activities.add(activityRow("Compound", c.getName(), "Recorded", "green", "—", "CompoundServlet"));
        }

        List<Experiment> experiments = edao.getExperimentsByStudent(studentId);
        int expLimit = Math.min(3, experiments.size());
        for (int i = 0; i < expLimit; i++) {
            Experiment e = experiments.get(i);
            activities.add(activityRow("Experiment", e.getTitle(), e.getStatus(),
                    statusClass(e.getStatus()), "—", "ExperimentServlet"));
        }

        List<Characterization> chars = chdao.getByStudent(studentId);
        int charLimit = Math.min(3, chars.size());
        for (int i = 0; i < charLimit; i++) {
            Characterization ch = chars.get(i);
            String name = ch.getExperimentTitle() != null ? ch.getExperimentTitle() : ch.getFileName();
            String date = ch.getUploadedAt() != null && ch.getUploadedAt().length() >= 10
                    ? ch.getUploadedAt().substring(0, 10) : "—";
            activities.add(activityRow("Characterization", name, ch.getStatus(),
                    statusClass(ch.getStatus()), date, "CharacterizationServlet"));
        }

        return activities;
    }

    private Map<String, String> activityRow(String type, String name, String status,
            String statusClass, String date, String link) {
        Map<String, String> row = new HashMap<>();
        row.put("type", type);
        row.put("name", name != null ? name : "—");
        row.put("status", status != null ? status : "—");
        row.put("statusClass", statusClass);
        row.put("date", date);
        row.put("link", link);
        return row;
    }

    private String statusClass(String status) {
        if (status == null) {
            return "gray";
        }
        switch (status.toUpperCase()) {
            case "APPROVED":
            case "RECORDED":
                return "green";
            case "REJECTED":
                return "red";
            case "DRAFT":
            case "SUBMITTED":
                return "yellow";
            default:
                return "gray";
        }
    }
}
