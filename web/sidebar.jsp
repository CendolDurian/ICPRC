<%-- 
    Document   : sidebar
    Created on : 21 Apr 2026, 10:25:38 am
    Author     : danis
    Role-aware: shows supervisor nav for SUPERVISOR, student nav otherwise
--%>

<%@ page contentType="text/html" pageEncoding="UTF-8" %>

<%
    String userName = (String) session.getAttribute("userName");
    String role = (String) session.getAttribute("role");
    boolean isSup = "SUPERVISOR".equals(role);
%>

<div class="sidebar">

    <h2 class="logo">ICPRC</h2>

    <div class="user-info">
        <p><%= userName != null ? userName : (isSup ? "Supervisor" : "Student")%></p>
        <% if (role != null) {%>
        <p style="font-size:12px; color:#94a3b8;"><%= role%></p>
        <% } %>
    </div>

    <ul class="menu">
        <% if (isSup) { %>
        <li><a href="supervisorDashboard">Dashboard</a></li>
        <li><a href="ReviewServlet?tab=experiments">Review Submissions</a></li>
        <li><a href="ReviewServlet?tab=characterizations">Characterizations</a></li>
        <li><a href="RepositoryServlet">Repository</a></li>
            <% } else { %>
        <li><a href="dashboard">Dashboard</a></li>
        <li><a href="CompoundServlet">Compound Management</a></li>
        <li><a href="ExperimentServlet">Experiment Management</a></li>
        <li><a href="CharacterizationServlet">Characterization</a></li>
        <li><a href="RepositoryServlet">Repository</a></li>
            <% }%>
        <li><a href="LogoutServlet">Logout</a></li>
    </ul>

</div>
