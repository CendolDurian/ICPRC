/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.ExperimentDAO;
import dao.SupervisorDAO;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/supervisorDashboard")
public class SupervisorDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp"); return;
        }
        if (!"SUPERVISOR".equals(session.getAttribute("role"))) {
            response.sendRedirect("dashboard"); return;
        }

        SupervisorDAO supDAO = new SupervisorDAO();
        ExperimentDAO expDAO = new ExperimentDAO();

        request.setAttribute("totalStudents",    supDAO.countTotalStudents());
        request.setAttribute("totalCompounds",   supDAO.countTotalCompounds());
        request.setAttribute("pendingReview",    expDAO.countByStatusAll("SUBMITTED"));
        request.setAttribute("totalApproved",    expDAO.countByStatusAll("APPROVED"));
        request.setAttribute("studentProgress",  supDAO.getStudentProgress());

        request.getRequestDispatcher("supervisorDashboard.jsp").forward(request, response);
    }
}
