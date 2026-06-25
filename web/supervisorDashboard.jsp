<%-- 
    Document   : supervisorDashboard
    Created on : 9 Jun 2026, 7:00:49 am
    Author     : danis
--%>

<%-- supervisorDashboard.jsp --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<%@ include file="header.jsp" %>

<%
    Integer totalStudents  = (Integer) request.getAttribute("totalStudents");
    Integer totalCompounds = (Integer) request.getAttribute("totalCompounds");
    Integer pendingReview  = (Integer) request.getAttribute("pendingReview");
    Integer totalApproved  = (Integer) request.getAttribute("totalApproved");
    if (totalStudents  == null) totalStudents  = 0;
    if (totalCompounds == null) totalCompounds = 0;
    if (pendingReview  == null) pendingReview  = 0;
    if (totalApproved  == null) totalApproved  = 0;

    List<Map<String,Object>> progress =
        (List<Map<String,Object>>) request.getAttribute("studentProgress");
%>

<div class="main-box">
    <h2>Supervisor Dashboard</h2>
    <p style="color:#6b7280; margin-bottom:24px;">
        Welcome back, <%= session.getAttribute("userName") %>. Here's your research oversight summary.
    </p>

    <!-- Stat cards -->
    <div class="grid">
        <div class="card blue"  style="padding:20px; border-radius:10px;">
            <div style="font-size:28px; font-weight:700;"><%= totalStudents %></div>
            <div style="font-size:13px; margin-top:4px;">Total Students</div>
        </div>
        <div class="card purple" style="padding:20px; border-radius:10px;">
            <div style="font-size:28px; font-weight:700;"><%= totalCompounds %></div>
            <div style="font-size:13px; margin-top:4px;">Total Compounds</div>
        </div>
        <div class="card yellow" style="padding:20px; border-radius:10px; color:#1e293b;">
            <div style="font-size:28px; font-weight:700;"><%= pendingReview %></div>
            <div style="font-size:13px; margin-top:4px;">Pending Review</div>
        </div>
        <div class="card green" style="padding:20px; border-radius:10px;">
            <div style="font-size:28px; font-weight:700;"><%= totalApproved %></div>
            <div style="font-size:13px; margin-top:4px;">Approved</div>
        </div>
    </div>

    <!-- Quick actions -->
    <div style="display:flex; gap:12px; margin-bottom:28px;">
        <a href="ReviewServlet?tab=experiments"
           style="background:#1e293b; color:white; padding:10px 20px; border-radius:8px;
                  text-decoration:none; font-weight:600; font-size:14px;">
            📋 Review Experiments
        </a>
        <a href="ReviewServlet?tab=characterizations"
           style="background:#0d9488; color:white; padding:10px 20px; border-radius:8px;
                  text-decoration:none; font-weight:600; font-size:14px;">
            📊 Review Characterizations
        </a>
        <a href="RepositoryServlet"
           style="background:#7c3aed; color:white; padding:10px 20px; border-radius:8px;
                  text-decoration:none; font-weight:600; font-size:14px;">
            📁 Repository
        </a>
    </div>

    <!-- Student Progress table -->
    <h3 style="margin-bottom:14px;">Student Progress</h3>
    <% if (progress == null || progress.isEmpty()) { %>
    <p style="color:#6b7280;">No student data yet. Make sure students table is populated.</p>
    <% } else { %>
    <table style="width:100%; border-collapse:collapse; font-size:14px;">
        <thead>
            <tr style="background:#f1f5f9; text-align:left;">
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Student</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Matric No</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0; text-align:center;">Compounds</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0; text-align:center;">Experiments</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0; text-align:center;">Approved</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0; text-align:center;">Pending</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0; text-align:center;">Chars</th>
                <th style="padding:10px 14px; border-bottom:2px solid #e2e8f0;">Progress</th>
            </tr>
        </thead>
        <tbody>
        <% for (Map<String,Object> s : progress) {
            int totalExp  = (Integer) s.get("totalExp");
            int approved  = (Integer) s.get("approvedExp");
            int pct = totalExp > 0 ? (approved * 100 / totalExp) : 0;
        %>
        <tr style="border-bottom:1px solid #e2e8f0;">
            <td style="padding:12px 14px; font-weight:600;"><%= s.get("name") %></td>
            <td style="padding:12px 14px; color:#64748b; font-size:12px; font-family:monospace;"><%= s.get("matricNo") %></td>
            <td style="padding:12px 14px; text-align:center;"><%= s.get("totalCompounds") %></td>
            <td style="padding:12px 14px; text-align:center;"><%= totalExp %></td>
            <td style="padding:12px 14px; text-align:center; color:#16a34a; font-weight:600;"><%= approved %></td>
            <td style="padding:12px 14px; text-align:center; color:#d97706; font-weight:600;"><%= s.get("pendingExp") %></td>
            <td style="padding:12px 14px; text-align:center;"><%= s.get("totalChar") %></td>
            <td style="padding:12px 14px; min-width:140px;">
                <div style="background:#e2e8f0; border-radius:20px; height:8px; width:120px;">
                    <div style="background:#0d9488; border-radius:20px; height:8px; width:<%= pct %>%;"></div>
                </div>
                <span style="font-size:11px; color:#64748b; margin-top:2px; display:block;"><%= pct %>%</span>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>

<%@ include file="footer.jsp" %>
