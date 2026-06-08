package controller;

import dao.CompoundDAO;
import dao.ExperimentDAO;
import dao.ImageDAO;
import dao.StepDAO;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import model.Compound;
import model.Experiment;

@WebServlet(name = "ExperimentServlet", urlPatterns = {"/ExperimentServlet"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 50 * 1024 * 1024
)
public class ExperimentServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "uploads";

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

        request.setAttribute("compoundList", cdao.getAllCompounds(studentId));
        request.setAttribute("expList", edao.getExperimentsByStudent(studentId));
        request.getRequestDispatcher("experiment.jsp").forward(request, response);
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

        String action = request.getParameter("action");
        if (action == null) {
            response.sendRedirect("ExperimentServlet");
            return;
        }

        if ("submit".equals(action)) {
            handleSubmit(request, response, studentId);
            return;
        }

        if ("create".equals(action)) {
            handleCreate(request, response, studentId);
        }
    }

    private void handleSubmit(HttpServletRequest request, HttpServletResponse response, int studentId)
            throws IOException {
        try {
            int expId = Integer.parseInt(request.getParameter("expId"));
            boolean ok = new ExperimentDAO().updateStatus(expId, studentId, "SUBMITTED");
            if (ok) {
                response.sendRedirect("ExperimentServlet?submitted=1");
                return;
            }
        } catch (NumberFormatException ignored) {
        }
        response.sendRedirect("ExperimentServlet");
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response, int studentId)
            throws ServletException, IOException {

        String title = request.getParameter("title");
        String compoundIdStr = request.getParameter("compoundId");
        String[] steps = request.getParameterValues("stepDesc[]");

        if (title == null || title.trim().isEmpty()) {
            forwardWithError(request, response, studentId, "Experiment title is required.");
            return;
        }

        if (compoundIdStr == null || compoundIdStr.trim().isEmpty()) {
            forwardWithError(request, response, studentId, "Please select a compound.");
            return;
        }

        if (steps == null || steps.length == 0) {
            forwardWithError(request, response, studentId, "Add at least one experiment step.");
            return;
        }

        int compoundId;
        try {
            compoundId = Integer.parseInt(compoundIdStr.trim());
        } catch (NumberFormatException e) {
            forwardWithError(request, response, studentId, "Invalid compound selected.");
            return;
        }

        boolean hasStepText = false;
        for (String step : steps) {
            if (step != null && !step.trim().isEmpty()) {
                hasStepText = true;
                break;
            }
        }
        if (!hasStepText) {
            forwardWithError(request, response, studentId, "Each step must have a description.");
            return;
        }

        ExperimentDAO expDAO = new ExperimentDAO();
        int expId = expDAO.createExperiment(title.trim(), compoundId, studentId);
        if (expId <= 0) {
            forwardWithError(request, response, studentId, "Could not save experiment. Please try again.");
            return;
        }

        StepDAO stepDAO = new StepDAO();
        ImageDAO imgDAO = new ImageDAO();
        String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        int stepNo = 1;
        for (int i = 0; i < steps.length; i++) {
            String desc = steps[i] != null ? steps[i].trim() : "";
            if (desc.isEmpty()) {
                continue;
            }

            int stepId = stepDAO.addStep(expId, desc, stepNo++);
            if (stepId <= 0) {
                continue;
            }

            Part filePart = request.getPart("image" + i);
            if (filePart == null || filePart.getSize() == 0) {
                continue;
            }

            String originalName = getFileName(filePart);
            if (originalName == null || originalName.isEmpty()) {
                continue;
            }

            String savedName = System.currentTimeMillis() + "_" + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
            filePart.write(uploadPath + File.separator + savedName);
            imgDAO.addImage(stepId, savedName);
        }

        response.sendRedirect("ExperimentServlet?success=1");
    }

    private void forwardWithError(HttpServletRequest request, HttpServletResponse response,
            int studentId, String message) throws ServletException, IOException {
        request.setAttribute("errorMsg", message);
        request.setAttribute("compoundList", new CompoundDAO().getAllCompounds(studentId));
        request.setAttribute("expList", new ExperimentDAO().getExperimentsByStudent(studentId));
        request.getRequestDispatcher("experiment.jsp").forward(request, response);
    }

    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        if (contentDisposition == null) {
            return null;
        }
        for (String token : contentDisposition.split(";")) {
            token = token.trim();
            if (token.startsWith("filename")) {
                String name = token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
                return new File(name).getName();
            }
        }
        return null;
    }
}
