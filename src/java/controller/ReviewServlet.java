/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.ExperimentDAO;
import dao.StepDAO;
import dao.SupervisorDAO;
import java.io.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.util.List;
import model.Characterization;
import model.Experiment;
import model.ExperimentStep;

@WebServlet("/ReviewServlet")
public class ReviewServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (!isSupervisor(session)) {
            response.sendRedirect("login.jsp");
            return;
        }

        // ── Stream characterization file for supervisor preview ─────────────
        String fileParam = request.getParameter("file");
        if (fileParam != null) {
            handleCharFile(request, response, fileParam);
            return;
        }

        // ── Characterization detail: ?viewChar=<id> ─────────────────────────
        String viewCharParam = request.getParameter("viewChar");
        if (viewCharParam != null) {
            try {
                int charId = Integer.parseInt(viewCharParam);
                Characterization ch = new SupervisorDAO().getCharacterizationById(charId);
                if (ch == null) {
                    response.sendRedirect("ReviewServlet?tab=characterizations");
                    return;
                }
                request.setAttribute("characterization", ch);
                request.getRequestDispatcher("characterizationDetail.jsp").forward(request, response);
                return;
            } catch (NumberFormatException e) {
                response.sendRedirect("ReviewServlet?tab=characterizations");
                return;
            }
        }

        // ── Experiment detail: ?view=<experimentId> ─────────────────────────
        String viewParam = request.getParameter("view");
        if (viewParam != null) {
            try {
                int expId = Integer.parseInt(viewParam);

                Experiment exp = new ExperimentDAO().getById(expId);
                if (exp == null) {
                    response.sendRedirect("ReviewServlet?tab=experiments");
                    return;
                }

                List<ExperimentStep> steps = new StepDAO().getStepsWithImages(expId);

                request.setAttribute("experiment", exp);
                request.setAttribute("steps", steps);
                request.getRequestDispatcher("experimentDetail.jsp").forward(request, response);
                return;
            } catch (NumberFormatException e) {
                response.sendRedirect("ReviewServlet?tab=experiments");
                return;
            }
        }

        // ── List view ────────────────────────────────────────────────────────
        String tab = request.getParameter("tab");
        if (tab == null) {
            tab = "experiments";
        }

        SupervisorDAO supDAO = new SupervisorDAO();
        ExperimentDAO expDAO = new ExperimentDAO();

        List<Experiment> experiments = expDAO.getAllExperiments();
        request.setAttribute("experiments", experiments);

        String statusFilter = request.getParameter("status");
        if (statusFilter == null) {
            statusFilter = "ALL";
        }
        List<Characterization> chars = supDAO.getAllCharacterizations(statusFilter);
        request.setAttribute("charList", chars);
        request.setAttribute("statusFilter", statusFilter);
        request.setAttribute("activeTab", tab);

        request.getRequestDispatcher("reviewSubmissions.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (!isSupervisor(session)) {
            response.sendRedirect("login.jsp");
            return;
        }

        int supervisorId = (Integer) session.getAttribute("userId");
        String action = request.getParameter("action");

        if ("approveExp".equals(action) || "rejectExp".equals(action)) {
            int expId = Integer.parseInt(request.getParameter("expId"));
            String status = "approveExp".equals(action) ? "APPROVED" : "REJECTED";
            new ExperimentDAO().updateStatus(expId, status);

            String comment = request.getParameter("comment");
            if (comment != null && !comment.trim().isEmpty()) {
                new SupervisorDAO().addComment(supervisorId, "STEP", null, null, comment.trim());
            }
            response.sendRedirect("ReviewServlet?view=" + expId + "&msg=done");
            return;
        }

        if ("approveChar".equals(action) || "rejectChar".equals(action)) {
            int charId = Integer.parseInt(request.getParameter("charId"));
            String status = "approveChar".equals(action) ? "APPROVED" : "REJECTED";
            SupervisorDAO supDAO = new SupervisorDAO();
            supDAO.updateCharStatus(charId, status);

            String comment = request.getParameter("comment");
            if (comment != null && !comment.trim().isEmpty()) {
                supDAO.addComment(supervisorId, "CHARACTERIZATION", null, charId, comment.trim());
            }
            response.sendRedirect("ReviewServlet?viewChar=" + charId + "&msg=done");
            return;
        }

        if ("publish".equals(action)) {
            int charId = Integer.parseInt(request.getParameter("charId"));
            int expId = Integer.parseInt(request.getParameter("expId"));
            new SupervisorDAO().publishToRepository(expId, charId, supervisorId);
            response.sendRedirect("ReviewServlet?viewChar=" + charId + "&msg=published");
            return;
        }

        response.sendRedirect("ReviewServlet");
    }

    private void handleCharFile(HttpServletRequest request, HttpServletResponse response, String idStr)
            throws IOException {
        int charId;
        try {
            charId = Integer.parseInt(idStr.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect("ReviewServlet?tab=characterizations");
            return;
        }

        Characterization ch = new SupervisorDAO().getCharacterizationById(charId);
        if (ch == null || ch.getFilePath() == null || ch.getFileName() == null) {
            response.sendRedirect("ReviewServlet?tab=characterizations");
            return;
        }

        String relativePath = ch.getFilePath().replace("/", File.separator).replace("\\", File.separator);
        File file = new File(getServletContext().getRealPath("") + File.separator + relativePath);
        if (!file.exists() || !file.isFile()) {
            response.sendRedirect("ReviewServlet?viewChar=" + charId + "&msg=missing");
            return;
        }

        String contentType = getServletContext().getMimeType(file.getName());
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        boolean inline = contentType.startsWith("image/") || "application/pdf".equals(contentType);
        response.setContentType(contentType);
        response.setHeader("Content-Disposition",
                (inline ? "inline" : "attachment") + "; filename=\"" + ch.getFileName() + "\"");
        response.setContentLengthLong(file.length());

        try (InputStream in = new FileInputStream(file); OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
        }
    }

    private boolean isSupervisor(HttpSession session) {
        return session != null
                && session.getAttribute("userId") != null
                && "SUPERVISOR".equals(session.getAttribute("role"));
    }
}
