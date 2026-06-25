<%-- 
    Document   : reviewSubmissions
    Created on : 9 Jun 2026, 6:58:55 am
    Author     : danis
--%>

<%-- reviewSubmissions.jsp — tabbed: Experiments | Characterizations --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, model.Experiment, model.Characterization" %>
<%@ include file="header.jsp" %>

<%
    String activeTab    = (String) request.getAttribute("activeTab");
    if (activeTab == null) activeTab = "experiments";
    String statusFilter = (String) request.getAttribute("statusFilter");
    if (statusFilter == null) statusFilter = "ALL";
    String msg = request.getParameter("msg");

    List<Experiment>       experiments = (List<Experiment>)       request.getAttribute("experiments");
    List<Characterization> charList    = (List<Characterization>) request.getAttribute("charList");
    if (experiments == null) experiments = new ArrayList<>();
    if (charList    == null) charList    = new ArrayList<>();
%>

<div class="main-box">
    <h2>Review Submissions</h2>
    <p style="color:#6b7280; margin-bottom:20px;">
        Review and approve or reject student experiment and characterization submissions.
    </p>

    <% if (msg != null) { %>
    <div style="background:#dcfce7; border:1px solid #86efac; border-radius:8px;
                padding:12px 16px; margin-bottom:18px; color:#15803d; font-size:14px;">
        ✅ Action completed successfully.
    </div>
    <% } %>

    <!-- Tab bar -->
    <div style="display:flex; border-bottom:2px solid #e2e8f0; margin-bottom:24px;">
        <a href="ReviewServlet?tab=experiments"
           style="padding:10px 24px; text-decoration:none; font-weight:600; font-size:14px;
                  border-bottom:<%= "experiments".equals(activeTab)
                      ? "2px solid #1e293b; color:#1e293b; margin-bottom:-2px;"
                      : "none; color:#64748b;" %>">
            🔬 Experiments (<%= experiments.size() %>)
        </a>
        <a href="ReviewServlet?tab=characterizations"
           style="padding:10px 24px; text-decoration:none; font-weight:600; font-size:14px;
                  border-bottom:<%= "characterizations".equals(activeTab)
                      ? "2px solid #1e293b; color:#1e293b; margin-bottom:-2px;"
                      : "none; color:#64748b;" %>">
            📊 Characterizations (<%= charList.size() %>)
        </a>
    </div>

    <!-- ══ EXPERIMENTS TAB ══════════════════════════════════════════════════ -->
    <% if ("experiments".equals(activeTab)) { %>

    <% if (experiments.isEmpty()) { %>
    <p style="color:#6b7280; text-align:center; padding:40px;">No experiments found.</p>
    <% } else { %>
    <table style="width:100%; border-collapse:collapse; font-size:14px;">
        <thead>
            <tr style="background:#f8fafc; text-align:left;">
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Student</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Experiment Title</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Compound</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0; text-align:center;">Status</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0; text-align:center;">Actions</th>
            </tr>
        </thead>
        <tbody>
        <% for (Experiment exp : experiments) {
            String st = exp.getStatus();
            String badgeBg="#f1f5f9"; String badgeColor="#64748b";
            if ("SUBMITTED".equals(st)) { badgeBg="#dbeafe"; badgeColor="#1d4ed8"; }
            if ("APPROVED".equals(st))  { badgeBg="#dcfce7"; badgeColor="#15803d"; }
            if ("REJECTED".equals(st))  { badgeBg="#fee2e2"; badgeColor="#b91c1c"; }
        %>
        <tr style="border-bottom:1px solid #e2e8f0;">
            <td style="padding:12px 14px; font-weight:600;">
                <%= exp.getStudentName() != null ? exp.getStudentName() : "—" %>
            </td>
            <td style="padding:12px 14px;"><%= exp.getTitle() %></td>
            <td style="padding:12px 14px; color:#64748b;">
                <%= exp.getCompoundName() != null ? exp.getCompoundName() : "—" %>
            </td>
            <td style="padding:12px 14px; text-align:center;">
                <span style="background:<%= badgeBg %>; color:<%= badgeColor %>;
                             padding:3px 10px; border-radius:20px;
                             font-size:11px; font-weight:700; font-family:monospace;">
                    <%= st %>
                </span>
            </td>
            <td style="padding:12px 14px; text-align:center; white-space:nowrap;">
                <!-- View steps & images — always visible -->
                <a href="ReviewServlet?view=<%= exp.getExperimentId() %>"
                   style="display:inline-block; background:#1e293b; color:white;
                          padding:6px 14px; border-radius:6px; font-size:12px;
                          font-weight:600; text-decoration:none; margin-right:6px;">
                    👁 View
                </a>
                <% if ("SUBMITTED".equals(st)) { %>
                <!-- Approve -->
                <form action="ReviewServlet" method="post" style="display:inline;">
                    <input type="hidden" name="action" value="approveExp">
                    <input type="hidden" name="expId" value="<%= exp.getExperimentId() %>">
                    <button type="submit"
                            style="background:#16a34a; color:white; border:none; padding:6px 14px;
                                   border-radius:6px; cursor:pointer; font-size:12px; font-weight:600;">
                        ✓ Approve
                    </button>
                </form>
                <!-- Reject -->
                <form action="ReviewServlet" method="post" style="display:inline; margin-left:4px;"
                      onsubmit="return fillComment(this);">
                    <input type="hidden" name="action" value="rejectExp">
                    <input type="hidden" name="expId" value="<%= exp.getExperimentId() %>">
                    <input type="hidden" name="comment" class="commentField" value="">
                    <button type="submit"
                            style="background:#dc2626; color:white; border:none; padding:6px 14px;
                                   border-radius:6px; cursor:pointer; font-size:12px; font-weight:600;">
                        ✗ Reject
                    </button>
                </form>
                <% } %>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>

    <!-- ══ CHARACTERIZATIONS TAB ════════════════════════════════════════════ -->
    <% } else { %>

    <div style="display:flex; gap:8px; margin-bottom:18px; flex-wrap:wrap;">
        <% for (String sf : new String[]{"ALL","SUBMITTED","APPROVED","REJECTED"}) {
            boolean active = sf.equals(statusFilter);
        %>
        <a href="ReviewServlet?tab=characterizations&status=<%= sf %>"
           style="padding:6px 16px; border-radius:20px; font-size:12px; font-weight:600;
                  text-decoration:none;
                  background:<%= active ? "#1e293b" : "#f1f5f9" %>;
                  color:<%= active ? "white" : "#64748b" %>;">
            <%= sf %>
        </a>
        <% } %>
    </div>

    <% if (charList.isEmpty()) { %>
    <p style="color:#6b7280; text-align:center; padding:40px;">No characterizations found.</p>
    <% } else { %>
    <table style="width:100%; border-collapse:collapse; font-size:14px;">
        <thead>
            <tr style="background:#f8fafc; text-align:left;">
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Student</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Experiment</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Compound</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Type</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">File</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0; text-align:center;">Status</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Uploaded</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0; text-align:center;">Actions</th>
            </tr>
        </thead>
        <tbody>
        <% for (Characterization ch : charList) {
            String st = ch.getStatus();
            String badgeBg="#f1f5f9"; String badgeColor="#64748b";
            if ("SUBMITTED".equals(st)) { badgeBg="#dbeafe"; badgeColor="#1d4ed8"; }
            if ("APPROVED".equals(st))  { badgeBg="#dcfce7"; badgeColor="#15803d"; }
            if ("REJECTED".equals(st))  { badgeBg="#fee2e2"; badgeColor="#b91c1c"; }
            String typeLabel = ch.getType();
            if ("UVVIS".equals(typeLabel))         typeLabel = "UV-Vis";
            if ("MELTING_POINT".equals(typeLabel)) typeLabel = "Melting Pt";
        %>
        <tr style="border-bottom:1px solid #e2e8f0;">
            <td style="padding:11px 14px; font-weight:600;">
                <%= ch.getStudentName() != null ? ch.getStudentName() : "—" %>
            </td>
            <td style="padding:11px 14px;">
                <%= ch.getExperimentTitle() != null ? ch.getExperimentTitle() : "—" %>
            </td>
            <td style="padding:11px 14px; color:#64748b;">
                <%= ch.getCompoundName() != null ? ch.getCompoundName() : "—" %>
            </td>
            <td style="padding:11px 14px;">
                <span style="background:#f1f5f9; color:#374151;
                             padding:3px 9px; border-radius:20px; font-size:11px; font-weight:700;">
                    <%= typeLabel %>
                </span>
            </td>
            <td style="padding:11px 14px; font-size:12px; font-family:monospace; color:#64748b;">
                <a href="ReviewServlet?viewChar=<%= ch.getCharacterizationId() %>"
                   style="color:#2563eb; text-decoration:none;">
                    📄 <%= ch.getFileName() != null && ch.getFileName().length() > 22
                          ? ch.getFileName().substring(0,20)+"..." : ch.getFileName() %>
                </a>
            </td>
            <td style="padding:11px 14px; text-align:center;">
                <span style="background:<%= badgeBg %>; color:<%= badgeColor %>;
                             padding:3px 10px; border-radius:20px;
                             font-size:11px; font-weight:700; font-family:monospace;">
                    <%= st %>
                </span>
            </td>
            <td style="padding:11px 14px; font-size:12px; color:#64748b;">
                <%= ch.getUploadedAt() != null && ch.getUploadedAt().length() >= 10
                    ? ch.getUploadedAt().substring(0,10) : "—" %>
            </td>
            <td style="padding:11px 14px; text-align:center; white-space:nowrap;">
                <a href="ReviewServlet?viewChar=<%= ch.getCharacterizationId() %>"
                   style="display:inline-block; background:#1e293b; color:white;
                          padding:5px 12px; border-radius:6px; font-size:11px;
                          font-weight:600; text-decoration:none; margin-right:6px;">
                    👁 View
                </a>
            <% if ("SUBMITTED".equals(st)) { %>
                <span style="color:#94a3b8; font-size:11px;">Review file to approve</span>
            <% } else if ("APPROVED".equals(st)) { %>
                <form action="ReviewServlet" method="post" style="display:inline;">
                    <input type="hidden" name="action" value="publish">
                    <input type="hidden" name="charId" value="<%= ch.getCharacterizationId() %>">
                    <input type="hidden" name="expId"  value="<%= ch.getExperimentId() %>">
                    <button type="submit"
                            style="background:#7c3aed; color:white; border:none; padding:5px 12px;
                                   border-radius:6px; cursor:pointer; font-size:11px; font-weight:600;">
                        📤 Publish
                    </button>
                </form>
            <% } else { %>
                <span style="color:#94a3b8; font-size:12px;">—</span>
            <% } %>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
    <% } %>

</div>

<script>
function fillComment(form) {
    var reason = prompt("Optional: Enter feedback or reason for rejection:");
    if (reason === null) return false;
    form.querySelector('.commentField').value = reason || "";
    return true;
}
</script>

<%@ include file="footer.jsp" %>
