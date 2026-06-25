<%-- 
    Document   : experimentDetail
    Created on : 9 Jun 2026, 12:54:14 pm
    Author     : danis
--%>

<%-- experimentDetail.jsp — Supervisor view of one experiment's steps and images --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, model.Experiment, model.ExperimentStep, model.StepImage" %>
<%@ include file="header.jsp" %>

<%
    Experiment          exp   = (Experiment)          request.getAttribute("experiment");
    List<ExperimentStep> steps = (List<ExperimentStep>) request.getAttribute("steps");
    if (steps == null) steps = new ArrayList<>();
    String msg = request.getParameter("msg");

    String st = exp != null ? exp.getStatus() : "DRAFT";
    String badgeBg = "#f1f5f9"; String badgeColor = "#64748b";
    if ("SUBMITTED".equals(st)) { badgeBg="#dbeafe"; badgeColor="#1d4ed8"; }
    if ("APPROVED".equals(st))  { badgeBg="#dcfce7"; badgeColor="#15803d"; }
    if ("REJECTED".equals(st))  { badgeBg="#fee2e2"; badgeColor="#b91c1c"; }
%>

<div class="main-box">

    <!-- Back link -->
    <a href="ReviewServlet?tab=experiments"
       style="display:inline-flex; align-items:center; gap:6px; font-size:13px;
       color:#64748b; text-decoration:none; margin-bottom:20px;">
        ← Back to Review Submissions
    </a>

    <!-- Success banner after approve/reject -->
    <% if ("done".equals(msg)) { %>
    <div style="background:#dcfce7; border:1px solid #4ade80; border-radius:8px;
         padding:12px 16px; margin-bottom:18px; color:#166534; font-size:14px;">
        ✅ Action applied successfully.
    </div>
    <% } %>

    <!-- Experiment header card -->
    <div style="background:#fff; border:1px solid #e2e8f0; border-radius:10px;
         padding:22px 26px; margin-bottom:24px;">
        <div style="display:flex; align-items:flex-start; justify-content:space-between; flex-wrap:wrap; gap:12px;">
            <div>
                <h2 style="margin:0 0 6px; font-size:20px;">
                    <%= exp != null ? exp.getTitle() : "—" %>
                </h2>
                <p style="margin:0; color:#64748b; font-size:14px;">
                    Student: <strong><%= exp != null && exp.getStudentName() != null ? exp.getStudentName() : "—" %></strong>
                    &nbsp;|&nbsp;
                    Compound: <strong><%= exp != null && exp.getCompoundName() != null ? exp.getCompoundName() : "—" %></strong>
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

    <!-- Steps and images -->
    <h3 style="margin-bottom:16px;">Experiment Steps</h3>

    <% if (steps.isEmpty()) { %>
    <div style="background:#fff; border:1px solid #e2e8f0; border-radius:10px;
         padding:40px; text-align:center; color:#94a3b8;">
        No steps recorded for this experiment.
    </div>
    <% } else {
        for (ExperimentStep step : steps) {
    %>
    <div style="background:#fff; border:1px solid #e2e8f0; border-radius:10px;
         padding:20px 24px; margin-bottom:16px;">

        <!-- Step header -->
        <div style="display:flex; align-items:center; gap:12px; margin-bottom:14px;">
            <div style="width:32px; height:32px; background:#1e293b; color:#fff;
                 border-radius:50%; display:flex; align-items:center;
                 justify-content:center; font-size:14px; font-weight:700;
                 flex-shrink:0;">
                <%= step.getStepNo() %>
            </div>
            <h4 style="margin:0; font-size:15px; color:#1e293b;">
                Step <%= step.getStepNo() %>
            </h4>
        </div>

        <!-- Description -->
        <p style="margin:0 0 16px; color:#374151; font-size:14px; line-height:1.7;
           background:#f8fafc; border-left:3px solid #1e293b;
           padding:10px 14px; border-radius:0 6px 6px 0;">
            <%= step.getDescription() %>
        </p>

        <!-- Images -->
        <%
            List<StepImage> images = step.getImages();
            if (images != null && !images.isEmpty()) {
        %>
        <div style="display:flex; flex-wrap:wrap; gap:12px; margin-top:4px;">
            <% for (StepImage img : images) {
                String path = img.getFilePath() != null ? img.getFilePath() : "";
                boolean isImage = path.toLowerCase().matches(".*\\.(png|jpg|jpeg|gif)");
            %>
            <div style="border:1px solid #e2e8f0; border-radius:8px; overflow:hidden;
                 background:#f8fafc; text-align:center;">
                <% if (isImage) { %>
                <a href="<%= path %>" target="_blank">
                    <img src="<%= path %>"
                         alt="<%= img.getFileName() %>"
                         style="max-width:200px; max-height:160px;
                         object-fit:cover; display:block; cursor:pointer;">
                </a>
                <p style="margin:6px 8px; font-size:11px; color:#64748b;
                   font-family:monospace; word-break:break-all;">
                    <%= img.getFileName() %>
                </p>
                <% } else { %>
                <div style="padding:20px 28px;">
                    <div style="font-size:32px; margin-bottom:8px;">📄</div>
                    <a href="<%= path %>" target="_blank"
                       style="font-size:12px; color:#2563eb; font-family:monospace;
                       word-break:break-all;">
                        <%= img.getFileName() %>
                    </a>
                </div>
                <% } %>
            </div>
            <% } %>
        </div>
        <% } else { %>
        <p style="margin:0; font-size:13px; color:#94a3b8; font-style:italic;">
            No image uploaded for this step.
        </p>
        <% } %>

    </div>
    <% } } %>

    <!-- Approve / Reject panel — only if SUBMITTED -->
    <% if ("SUBMITTED".equals(st)) { %>
    <div style="background:#fff; border:1px solid #e2e8f0; border-radius:10px;
         padding:22px 26px; margin-top:8px;">
        <h3 style="margin:0 0 16px; font-size:16px;">Decision</h3>

        <div style="display:flex; gap:12px; align-items:flex-start; flex-wrap:wrap;">

            <!-- Approve -->
            <form action="ReviewServlet" method="post">
                <input type="hidden" name="action" value="approveExp">
                <input type="hidden" name="expId"  value="<%= exp.getExperimentId() %>">
                <button type="submit"
                        style="background:#16a34a; color:white; border:none;
                        padding:10px 26px; border-radius:8px; cursor:pointer;
                        font-size:14px; font-weight:700;">
                    ✓ Approve Experiment
                </button>
            </form>

            <!-- Reject with comment -->
            <form action="ReviewServlet" method="post"
                  style="display:flex; flex-direction:column; gap:8px; flex:1; min-width:260px;">
                <input type="hidden" name="action" value="rejectExp">
                <input type="hidden" name="expId"  value="<%= exp.getExperimentId() %>">
                <textarea name="comment" rows="3"
                          placeholder="Rejection reason / feedback for student (optional)"
                          style="width:100%; padding:10px; border:1.5px solid #e2e8f0;
                          border-radius:8px; font-size:13px; resize:vertical;
                          font-family:inherit;"></textarea>
                <button type="submit"
                        style="background:#dc2626; color:white; border:none;
                        padding:10px 26px; border-radius:8px; cursor:pointer;
                        font-size:14px; font-weight:700; align-self:flex-start;">
                    ✗ Reject Experiment
                </button>
            </form>

        </div>
    </div>
    <% } %>

</div>

<%@ include file="footer.jsp" %>
