/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.ExperimentDAO;
import dao.ImageDAO;
import dao.StepDAO;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.Experiment;

/**
 *
 * @author danis
 */
@WebServlet(name = "ExperimentServlet", urlPatterns = {"/ExperimentServlet"})
public class ExperimentServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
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

        int studentId = 1;

        ExperimentDAO dao = new ExperimentDAO();
        List<Experiment> list = dao.getExperimentsByStudent(studentId);

        request.setAttribute("expList", list);
        request.getRequestDispatcher("experiment.jsp").forward(request, response);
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

        String action = request.getParameter("action");

        if ("create".equals(action)) {

            String title = request.getParameter("title");
            int compoundId = Integer.parseInt(request.getParameter("compoundId"));
            int studentId = 1; // replace with session user

            ExperimentDAO expDAO = new ExperimentDAO();
            int expId = expDAO.createExperiment(title, compoundId, studentId);

            String[] steps = request.getParameterValues("stepDesc");

            StepDAO stepDAO = new StepDAO();
            ImageDAO imgDAO = new ImageDAO();

            int stepNo = 1;

            for (int i = 0; i < steps.length; i++) {

                int stepId = stepDAO.addStep(expId, steps[i], stepNo++);

                Part filePart = request.getPart("image" + i);
                String fileName = filePart.getSubmittedFileName();

                if (fileName != null && !fileName.isEmpty()) {
                    String uploadPath = getServletContext().getRealPath("") + "uploads";
                    filePart.write(uploadPath + File.separator + fileName);
                    imgDAO.addImage(stepId, fileName);
                }
            }

            response.sendRedirect("experiment.jsp?success=1");
        }

        if ("submit".equals(action)) {
            int expId = Integer.parseInt(request.getParameter("expId"));
            new ExperimentDAO().updateStatus(expId, "SUBMITTED");
            response.sendRedirect("experiment.jsp?submitted=1");
        }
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
