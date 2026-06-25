/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.CharacterizationDAO;
import model.Characterization;
import model.Experiment;

import java.io.*;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "CharacterizationServlet", urlPatterns = {"/CharacterizationServlet"})
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,      // 1 MB — buffer before writing to disk
    maxFileSize       = 20 * 1024 * 1024, // 20 MB max per file
    maxRequestSize    = 25 * 1024 * 1024  // 25 MB max total
)
public class CharacterizationServlet extends HttpServlet {

    // Folder on server where characterization files are saved
    // Adjust this path to your Tomcat deployment folder
    private static final String UPLOAD_DIR = "characterization_uploads";

    // ── GET: show upload form + history table ────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        int studentId = (Integer) session.getAttribute("userId");

        CharacterizationDAO dao = new CharacterizationDAO();

        // Load approved experiments for dropdown
        List<Experiment> approvedExps = dao.getApprovedExperiments(studentId);
        request.setAttribute("approvedExps", approvedExps);

        // Load existing characterizations for the history table
        List<Characterization> charList = dao.getByStudent(studentId);
        request.setAttribute("charList", charList);

        request.getRequestDispatcher("characterization.jsp").forward(request, response);
    }

    // ── POST: save uploaded file + insert DB record ──────────────────────────
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        int studentId = (Integer) session.getAttribute("userId");

        String expIdStr = request.getParameter("experimentId");
        String type     = request.getParameter("charType");

        // Validate required fields
        if (expIdStr == null || expIdStr.trim().isEmpty() || type == null || type.trim().isEmpty()) {
            request.setAttribute("errorMsg", "Please select an experiment and characterization type.");
            doGet(request, response);
            return;
        }

        int experimentId;
        try {
            experimentId = Integer.parseInt(expIdStr.trim());
        } catch (NumberFormatException e) {
            request.setAttribute("errorMsg", "Invalid experiment selected.");
            doGet(request, response);
            return;
        }

        // Validate type against allowed ENUM values
        if (!type.equals("FTIR") && !type.equals("UVVIS") && !type.equals("MELTING_POINT")) {
            request.setAttribute("errorMsg", "Invalid characterization type.");
            doGet(request, response);
            return;
        }

        // Handle file upload
        Part filePart = request.getPart("charFile");
        if (filePart == null || filePart.getSize() == 0) {
            request.setAttribute("errorMsg", "Please select a file to upload.");
            doGet(request, response);
            return;
        }

        String originalFileName = getFileName(filePart);
        if (originalFileName == null || originalFileName.isEmpty()) {
            request.setAttribute("errorMsg", "Could not read the uploaded file name.");
            doGet(request, response);
            return;
        }

        // Validate allowed extensions: pdf, png, jpg, jpeg
        String ext = originalFileName.contains(".")
                   ? originalFileName.substring(originalFileName.lastIndexOf('.') + 1).toLowerCase()
                   : "";
        if (!ext.equals("pdf") && !ext.equals("png") && !ext.equals("jpg") && !ext.equals("jpeg")) {
            request.setAttribute("errorMsg", "Only PDF, PNG, JPG files are allowed.");
            doGet(request, response);
            return;
        }

        // Create unique filename to avoid collisions
        String savedFileName = System.currentTimeMillis() + "_" + originalFileName.replaceAll("[^a-zA-Z0-9._-]", "_");

        // Determine save path (relative to application root)
        String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        String filePath = UPLOAD_DIR + "/" + savedFileName;
        filePart.write(uploadPath + File.separator + savedFileName);

        // Look up compound_id from the experiment
        CharacterizationDAO dao = new CharacterizationDAO();
        int compoundId = dao.getCompoundIdForExperiment(experimentId);

        if (compoundId == -1) {
            request.setAttribute("errorMsg", "Could not find the compound linked to this experiment.");
            doGet(request, response);
            return;
        }

        // Build model and insert
        Characterization ch = new Characterization();
        ch.setExperimentId(experimentId);
        ch.setCompoundId(compoundId);
        ch.setType(type);
        ch.setFileName(originalFileName);
        ch.setFilePath(filePath);

        int newId = dao.insert(ch);

        if (newId == -1) {
            request.setAttribute("errorMsg", "Database save failed. Please try again.");
            doGet(request, response);
            return;
        }

        // Success — redirect to prevent form re-submit
        response.sendRedirect("CharacterizationServlet?success=1");
    }

    // Extract original file name from Part header
    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        if (contentDisposition == null) return null;
        for (String token : contentDisposition.split(";")) {
            token = token.trim();
            if (token.startsWith("filename")) {
                String name = token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
                // Handle Windows paths
                return new File(name).getName();
            }
        }
        return null;
    }
}
