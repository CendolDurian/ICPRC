<%-- 
    Document   : sidebar
    Created on : 21 Apr 2026, 10:25:38 am
    Author     : danis
--%>

<%@ page contentType="text/html" pageEncoding="UTF-8" %>

<div class="sidebar">

    <h2 class="logo">ICPRC</h2>

    <!-- Optional: show logged-in user -->
    <div class="user-info">
        <p>Student</p>
    </div>

    <ul class="menu">
        <li><a href="studentDashboard.jsp">Dashboard</a></li>
        <li><a href="CompoundServlet">Compound Management</a></li>
        <li><a href="ExperimentServlet">Experiment Management</a></li>
        <li><a href="CharacterizationServlet">Characterization</a></li>
        <li><a href="RepositoryServlet">Repository</a></li>
        <li><a href="LogoutServlet">Logout</a></li>
    </ul>

</div>
