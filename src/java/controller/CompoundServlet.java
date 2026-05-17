/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.CompoundDAO;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Compound;

@WebServlet(name = "CompoundServlet", urlPatterns = {"/CompoundServlet"})
public class CompoundServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        int studentId = (Integer) session.getAttribute("userId");

        // Delete action
        if ("delete".equals(request.getParameter("action"))) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                new CompoundDAO().deleteCompound(id, studentId);
            } catch (Exception ignored) {
            }
            response.sendRedirect("CompoundServlet");
            return;
        }

        List<Compound> list = new CompoundDAO().getAllCompounds(studentId);
        request.setAttribute("compoundList", list);
        request.setAttribute("studentId", studentId); // debug display
        request.getRequestDispatcher("compound.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        int studentId = (Integer) session.getAttribute("userId");

        String name = request.getParameter("name");
        String formula = request.getParameter("formula");
        String mwStr = request.getParameter("mw");
        String state = request.getParameter("state");

        // Validate
        if (name == null || name.trim().isEmpty()
                || formula == null || formula.trim().isEmpty()
                || mwStr == null || mwStr.trim().isEmpty()) {
            request.setAttribute("errorMsg", "Name, formula and molecular weight are required.");
            doGet(request, response);
            return;
        }

        double mw;
        try {
            mw = Double.parseDouble(mwStr.trim());
        } catch (NumberFormatException e) {
            request.setAttribute("errorMsg", "Molecular weight must be a valid number.");
            doGet(request, response);
            return;
        }

        Compound c = new Compound();
        c.setName(name.trim());
        c.setFormula(formula.trim());
        c.setMolecularWeight(mw);
        c.setPhysicalState(state != null ? state.trim() : "Solid");

        int newId = new CompoundDAO().insertCompound(c, studentId);

        if (newId == -1) {
            // Insert failed — most likely students table missing this student_id
            request.setAttribute("errorMsg",
                    "Save failed. Make sure your student record exists in the database. "
                    + "Ask your admin to run FIX_run_this_in_mysql.sql. "
                    + "(student_id used: " + studentId + ")");
            doGet(request, response);
            return;
        }

        response.sendRedirect("CompoundServlet");
    }
}
