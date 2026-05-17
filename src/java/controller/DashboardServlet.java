/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.CompoundDAO;
import dao.ExperimentDAO;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author danis
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ===== YOUR LOGIC HERE =====
        List<Map<String, String>> list = new ArrayList<>();

        Map<String, String> a = new HashMap<>();
        a.put("type", "Experiment");
        a.put("name", "Synthesis of Ferrocene");
        a.put("status", "Pending");
        a.put("statusClass", "yellow");
        a.put("date", "2026-01-31");

        list.add(a);

        // send to JSP
        request.setAttribute("activities", list);

        request.getRequestDispatcher("studentDashboard.jsp").forward(request, response);
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        Integer studentId = (Integer) session.getAttribute("userId");

        if (studentId == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        CompoundDAO cdao = new CompoundDAO();
        ExperimentDAO edao = new ExperimentDAO();

        int totalCompounds = cdao.countCompounds(studentId);
        int pendingExp = edao.countByStatus(studentId, "DRAFT");
        int approved = edao.countByStatus(studentId, "APPROVED");

        request.setAttribute("totalCompounds", totalCompounds);
        request.setAttribute("pendingExp", pendingExp);
        request.setAttribute("approved", approved);

        request.getRequestDispatcher("studentDashboard.jsp").forward(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
