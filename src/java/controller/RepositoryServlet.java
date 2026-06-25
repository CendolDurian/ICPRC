package controller;

import dao.RepositoryDAO;
import java.io.*;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import model.RepositoryItem;

@WebServlet(name = "RepositoryServlet", urlPatterns = {"/RepositoryServlet"})
public class RepositoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        int studentId = (Integer) session.getAttribute("userId");

        if ("download".equals(request.getParameter("action"))) {
            handleDownload(request, response, studentId);
            return;
        }

        List<RepositoryItem> repoList = new RepositoryDAO().getApprovedRecords(studentId);
        request.setAttribute("repoList", repoList);
        request.getRequestDispatcher("repository.jsp").forward(request, response);
    }

    private void handleDownload(HttpServletRequest request, HttpServletResponse response, int studentId)
            throws IOException {

        String idStr = request.getParameter("id");
        if (idStr == null) {
            response.sendRedirect("RepositoryServlet");
            return;
        }

        int charId;
        try {
            charId = Integer.parseInt(idStr.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect("RepositoryServlet");
            return;
        }

        RepositoryItem item = new RepositoryDAO().getCharacterizationForDownload(charId, studentId);
        if (item == null || item.getFilePath() == null || item.getFileName() == null) {
            response.sendRedirect("RepositoryServlet");
            return;
        }

        String relativePath = item.getFilePath().replace("/", File.separator).replace("\\", File.separator);
        File file = new File(getServletContext().getRealPath("") + File.separator + relativePath);
        if (!file.exists() || !file.isFile()) {
            response.sendRedirect("RepositoryServlet?error=file");
            return;
        }

        String contentType = getServletContext().getMimeType(file.getName());
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        response.setContentType(contentType);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + item.getFileName() + "\"");
        response.setContentLengthLong(file.length());

        try (InputStream in = new FileInputStream(file); OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
        }
    }
}
