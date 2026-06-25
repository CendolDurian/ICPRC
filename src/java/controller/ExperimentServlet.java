package controller;

import dao.CompoundDAO;
import dao.ExperimentDAO;
import dao.ImageDAO;
import dao.StepDAO;
import java.io.*;
import java.util.List;
import javax.servlet.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;
import model.Compound;
import model.Experiment;
import model.ExperimentStep;

@WebServlet(name = "ExperimentServlet", urlPatterns = {"/ExperimentServlet"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 50 * 1024 * 1024
)
public class ExperimentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        int studentId = (Integer) session.getAttribute("userId");

        // ── Edit mode: ?edit=<expId> — load draft into form ─────────────────
        String editParam = request.getParameter("edit");
        if (editParam != null) {
            try {
                int expId = Integer.parseInt(editParam);
                Experiment draft = new ExperimentDAO().getByIdAndStudent(expId, studentId);

                // Only DRAFT experiments can be edited
                if (draft == null || !"DRAFT".equals(draft.getStatus())) {
                    response.sendRedirect("ExperimentServlet");
                    return;
                }

                List<ExperimentStep> steps = new StepDAO().getStepsWithImages(expId);
                request.setAttribute("editExp", draft);
                request.setAttribute("editSteps", steps);
            } catch (NumberFormatException ignored) {
            }
        }

        request.setAttribute("compoundList", new CompoundDAO().getAllCompounds(studentId));
        request.setAttribute("expList", new ExperimentDAO().getExperimentsByStudent(studentId));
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

        // ── Submit draft for review ──────────────────────────────────────────
        if ("submit".equals(action)) {
            String expIdStr = request.getParameter("expId");
            if (expIdStr != null) {
                try {
                    int expId = Integer.parseInt(expIdStr);
                    // Verify ownership before changing status
                    Experiment exp = new ExperimentDAO().getByIdAndStudent(expId, studentId);
                    if (exp != null && "DRAFT".equals(exp.getStatus())) {
                        new ExperimentDAO().updateStatus(expId, "SUBMITTED");
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            response.sendRedirect("ExperimentServlet?submitted=1");
            return;
        }

        // ── Create new experiment (Save as Draft) ────────────────────────────
        if ("create".equals(action)) {
            String title = request.getParameter("title");
            String compStr = request.getParameter("compoundId");
            String[] steps = request.getParameterValues("stepDesc[]");

            if (!validateInputs(title, compStr, steps, request, response)) {
                return;
            }

            int compoundId;
            try {
                compoundId = Integer.parseInt(compStr);
            } catch (NumberFormatException e) {
                request.setAttribute("errorMsg", "Invalid compound.");
                doGet(request, response);
                return;
            }

            int expId = new ExperimentDAO().createExperiment(title.trim(), compoundId, studentId);
            if (expId <= 0) {
                request.setAttribute("errorMsg", "Failed to save experiment. Please try again.");
                doGet(request, response);
                return;
            }

            saveSteps(expId, steps, request);
            response.sendRedirect("ExperimentServlet?success=1");
            return;
        }

        // ── Update existing draft ────────────────────────────────────────────
        if ("update".equals(action)) {
            String expIdStr = request.getParameter("expId");
            String title = request.getParameter("title");
            String compStr = request.getParameter("compoundId");
            String[] steps = request.getParameterValues("stepDesc[]");

            if (expIdStr == null) {
                response.sendRedirect("ExperimentServlet");
                return;
            }
            if (!validateInputs(title, compStr, steps, request, response)) {
                return;
            }

            int expId, compoundId;
            try {
                expId = Integer.parseInt(expIdStr);
                compoundId = Integer.parseInt(compStr);
            } catch (NumberFormatException e) {
                request.setAttribute("errorMsg", "Invalid data.");
                doGet(request, response);
                return;
            }

            ExperimentDAO expDAO = new ExperimentDAO();
            boolean updated = expDAO.updateDraft(expId, studentId, title.trim(), compoundId);
            if (!updated) {
                request.setAttribute("errorMsg", "Could not update experiment. It may no longer be a draft.");
                doGet(request, response);
                return;
            }

            // Replace all steps: delete existing then re-insert
            StepDAO stepDAO = new StepDAO();
            stepDAO.deleteByExperimentId(expId);
            saveSteps(expId, steps, request);

            response.sendRedirect("ExperimentServlet?updated=1");
            return;
        }

        doGet(request, response);
    }

    // ── Shared helpers ───────────────────────────────────────────────────────
    private boolean validateInputs(String title, String compStr, String[] steps,
            HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (title == null || title.trim().isEmpty()) {
            request.setAttribute("errorMsg", "Experiment title is required.");
            doGet(request, response);
            return false;
        }
        if (compStr == null || compStr.trim().isEmpty()) {
            request.setAttribute("errorMsg", "Please select a compound.");
            doGet(request, response);
            return false;
        }
        if (steps == null || steps.length == 0) {
            request.setAttribute("errorMsg", "Add at least one experiment step.");
            doGet(request, response);
            return false;
        }
        return true;
    }

    private void saveSteps(int expId, String[] steps, HttpServletRequest request) {
        StepDAO stepDAO = new StepDAO();
        ImageDAO imgDAO = new ImageDAO();
        String uploadDir = getServletContext().getRealPath("") + File.separator + "uploads";
        new File(uploadDir).mkdirs();

        for (int i = 0; i < steps.length; i++) {
            if (steps[i] == null || steps[i].trim().isEmpty()) {
                continue;
            }
            int stepId = stepDAO.addStep(expId, steps[i].trim(), i + 1);
            try {
                Part part = request.getPart("image" + i);
                if (part != null && part.getSize() > 0) {
                    String orig = getFileName(part);
                    if (orig != null && !orig.isEmpty()) {
                        String saved = System.currentTimeMillis() + "_"
                                + orig.replaceAll("[^a-zA-Z0-9._-]", "_");
                        part.write(uploadDir + File.separator + saved);
                        imgDAO.addImage(stepId, orig, "uploads/" + saved);
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    private String getFileName(Part part) {
        String cd = part.getHeader("content-disposition");
        if (cd == null) {
            return null;
        }
        for (String token : cd.split(";")) {
            token = token.trim();
            if (token.startsWith("filename")) {
                return new File(token.substring(token.indexOf('=') + 1)
                        .trim().replace("\"", "")).getName();
            }
        }
        return null;
    }
}
