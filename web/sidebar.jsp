<%-- 
    Document   : sidebar
    Created on : 21 Apr 2026, 10:25:38 am
    Author     : danis
--%>

<%@ page contentType="text/html" pageEncoding="UTF-8" %>

<div class="sidebar">

    <h2 class="logo">ICPRC</h2>

    <div class="user-info">
        <%
            String userName = (String) session.getAttribute("userName");
            String role = (String) session.getAttribute("role");
        %>
        <p><%= userName != null ? userName : "Student" %></p>
        <% if (role != null) { %>
        <p style="font-size:12px; color:#94a3b8;"><%= role %></p>
        <% } %>
    </div>

    <ul class="menu">
        <li><a href="dashboard">Dashboard</a></li>
        <li><a href="CompoundServlet">Compound Management</a></li>
        <li><a href="ExperimentServlet">Experiment Management</a></li>
        <li><a href="CharacterizationServlet">Characterization</a></li>
        <li><a href="RepositoryServlet">Repository</a></li>
        <li><a href="LogoutServlet">Logout</a></li>
    </ul>

</div>
