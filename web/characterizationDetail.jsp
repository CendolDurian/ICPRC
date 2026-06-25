<%-- characterizationDetail.jsp — Supervisor preview before approve/reject --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="model.Characterization" %>
<%@ include file="header.jsp" %>

<%
    Characterization ch = (Characterization) request.getAttribute("characterization");
    if (ch == null) {
        response.sendRedirect("ReviewServlet?tab=characterizations");
        return;
    }

    String msg = request.getParameter("msg");
    String st = ch.getStatus();
    String badgeBg = "#f1f5f9"; String badgeColor = "#64748b";
    if ("SUBMITTED".equals(st)) { badgeBg="#dbeafe"; badgeColor="#1d4ed8"; }
    if ("APPROVED".equals(st))  { badgeBg="#dcfce7"; badgeColor="#15803d"; }
    if ("REJECTED".equals(st))  { badgeBg="#fee2e2"; badgeColor="#b91c1c"; }

    String typeLabel = ch.getType();
    if ("UVVIS".equals(typeLabel))         typeLabel = "UV-Vis";
    if ("MELTING_POINT".equals(typeLabel)) typeLabel = "Melting Point";

    String filePath = ch.getFilePath() != null ? ch.getFilePath() : "";
    String fileUrl = "ReviewServlet?file=" + ch.getCharacterizationId();
    String lower = filePath.toLowerCase();
    boolean isImage = lower.matches(".*\\.(png|jpg|jpeg|gif|webp)$");
    boolean isPdf = lower.endsWith(".pdf");
%>

<div class="main-box">

    <a href="ReviewServlet?tab=characterizations"
       style="display:inline-flex; align-items:center; gap:6px; font-size:13px;
       color:#64748b; text-decoration:none; margin-bottom:20px;">
        ← Back to Review Submissions
    </a>

    <% if ("done".equals(msg)) { %>
    <div style="background:#dcfce7; border:1px solid #4ade80; border-radius:8px;
         padding:12px 16px; margin-bottom:18px; color:#166534; font-size:14px;">
        ✅ Action applied successfully.
    </div>
    <% } %>
    <% if ("published".equals(msg)) { %>
    <div style="background:#ede9fe; border:1px solid #c4b5fd; border-radius:8px;
         padding:12px 16px; margin-bottom:18px; color:#5b21b6; font-size:14px;">
        📤 Published to repository.
    </div>
    <% } %>
    <% if ("missing".equals(msg)) { %>
    <div style="background:#fee2e2; border:1px solid #f87171; border-radius:8px;
         padding:12px 16px; margin-bottom:18px; color:#b91c1c; font-size:14px;">
        ⚠️ File not found on server.
    </div>
    <% } %>

    <div style="background:#fff; border:1px solid #e2e8f0; border-radius:10px;
         padding:22px 26px; margin-bottom:24px;">
        <div style="display:flex; align-items:flex-start; justify-content:space-between; flex-wrap:wrap; gap:12px;">
            <div>
                <h2 style="margin:0 0 6px; font-size:20px;"><%= typeLabel %> Characterization</h2>
                <p style="margin:0; color:#64748b; font-size:14px;">
                    Student: <strong><%= ch.getStudentName() != null ? ch.getStudentName() : "—" %></strong>
                    &nbsp;|&nbsp;
                    Experiment: <strong><%= ch.getExperimentTitle() != null ? ch.getExperimentTitle() : "—" %></strong>
                    &nbsp;|&nbsp;
                    Compound: <strong><%= ch.getCompoundName() != null ? ch.getCompoundName() : "—" %></strong>
                </p>
                <p style="margin:8px 0 0; color:#64748b; font-size:13px;">
                    File: <span style="font-family:monospace;"><%= ch.getFileName() %></span>
                    &nbsp;|&nbsp;
                    Uploaded: <%= ch.getUploadedAt() != null && ch.getUploadedAt().length() >= 10
                        ? ch.getUploadedAt().substring(0, 10) : "—" %>
                </p>
            </div>
            <span style="background:<%= badgeBg %>; color:<%= badgeColor %>;
                  padding:5px 14px; border-radius:20px;
                  font-size:12px; font-weight:700; font-family:monospace;
                  white-space:nowrap; align-self:center;">
                <%= st %>
            </span>
        </div>
    </div>

    <h3 style="margin-bottom:16px;">Submitted File Preview</h3>

    <div style="background:#fff; border:1px solid #e2e8f0; border-radius:10px;
         padding:24px; margin-bottom:24px; text-align:center;">

        <% if (isImage) { %>
        <a href="<%= fileUrl %>" target="_blank">
            <img src="<%= fileUrl %>"
                 alt="<%= ch.getFileName() %>"
                 style="max-width:100%; max-height:520px; object-fit:contain;
                 border:1px solid #e2e8f0; border-radius:8px; cursor:pointer;">
        </a>
        <p style="margin:12px 0 0; font-size:13px; color:#64748b;">
            Click image to open full size in a new tab
        </p>

        <% } else if (isPdf) { %>
        <iframe src="<%= fileUrl %>"
                style="width:100%; height:560px; border:1px solid #e2e8f0; border-radius:8px;"
                title="PDF preview"></iframe>
        <p style="margin:12px 0 0;">
            <a href="<%= fileUrl %>" target="_blank"
               style="color:#2563eb; font-size:13px; font-weight:600;">
                Open PDF in new tab
            </a>
        </p>

        <% } else { %>
        <div style="padding:30px;">
            <div style="font-size:48px; margin-bottom:12px;">📄</div>
            <p style="color:#64748b; margin-bottom:16px;">Preview not available for this file type.</p>
            <a href="<%= fileUrl %>" target="_blank"
               style="display:inline-block; background:#2563eb; color:white; padding:10px 20px;
               border-radius:8px; text-decoration:none; font-size:14px; font-weight:600;">
                Download / View File
            </a>
        </div>
        <% } %>
    </div>

    <% if ("SUBMITTED".equals(st)) { %>
    <div style="background:#fff; border:1px solid #e2e8f0; border-radius:10px;
         padding:22px 26px; margin-top:8px;">
        <h3 style="margin:0 0 8px; font-size:16px;">Decision</h3>
        <p style="margin:0 0 16px; color:#64748b; font-size:13px;">
            Review the file above before approving or rejecting this submission.
        </p>

        <div style="display:flex; gap:12px; align-items:flex-start; flex-wrap:wrap;">
            <form action="ReviewServlet" method="post">
                <input type="hidden" name="action" value="approveChar">
                <input type="hidden" name="charId" value="<%= ch.getCharacterizationId() %>">
                <button type="submit"
                        style="background:#16a34a; color:white; border:none;
                        padding:10px 26px; border-radius:8px; cursor:pointer;
                        font-size:14px; font-weight:700;">
                    ✓ Approve Characterization
                </button>
            </form>

            <form action="ReviewServlet" method="post"
                  style="display:flex; flex-direction:column; gap:8px; flex:1; min-width:260px;">
                <input type="hidden" name="action" value="rejectChar">
                <input type="hidden" name="charId" value="<%= ch.getCharacterizationId() %>">
                <textarea name="comment" rows="3"
                          placeholder="Rejection reason / feedback for student (optional)"
                          style="width:100%; padding:10px; border:1.5px solid #e2e8f0;
                          border-radius:8px; font-size:13px; resize:vertical;
                          font-family:inherit;"></textarea>
                <button type="submit"
                        style="background:#dc2626; color:white; border:none;
                        padding:10px 26px; border-radius:8px; cursor:pointer;
                        font-size:14px; font-weight:700; align-self:flex-start;">
                    ✗ Reject Characterization
                </button>
            </form>
        </div>
    </div>

    <% } else if ("APPROVED".equals(st)) { %>
    <div style="background:#fff; border:1px solid #e2e8f0; border-radius:10px;
         padding:22px 26px;">
        <form action="ReviewServlet" method="post" style="display:inline;">
            <input type="hidden" name="action" value="publish">
            <input type="hidden" name="charId" value="<%= ch.getCharacterizationId() %>">
            <input type="hidden" name="expId"  value="<%= ch.getExperimentId() %>">
            <button type="submit"
                    style="background:#7c3aed; color:white; border:none; padding:10px 22px;
                    border-radius:8px; cursor:pointer; font-size:14px; font-weight:700;">
                📤 Publish to Repository
            </button>
        </form>
    </div>
    <% } %>

</div>

<%@ include file="footer.jsp" %>
