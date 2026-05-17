<%-- 
    Document   : studentDashboard
    Created on : 21 Apr 2026, 8:23:01 am
    Author     : danis
--%>

<%@ page import="java.util.*" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>


<html>
    <head>
        <title>Student Dashboard</title>
        <link rel="stylesheet" href="css/style.css">
    </head>

    <body>
        <%@ include file="header.jsp" %>
        <div class="container">

            <h2>Dashboard</h2>
            <p>Welcome back! Here's an overview of your research activity.</p>

            <!-- Summary Cards -->
            <div class="grid">
                <div class="card blue">
                    Total Compounds: ${totalCompounds}
                </div>
                <div class="card yellow">
                    Pending Experiments: ${pendingExp}
                </div>
                <div class="card green">
                    Approved Records: ${approved}
                </div>
            </div>

            <!-- Recent Activity -->
            <div class="table-container">

                <h3>Recent Activity</h3>

                <table>
                    <thead>
                        <tr>
                            <th>Type</th>
                            <th>Name</th>
                            <th>Status</th>
                            <th>Date</th>
                            <th>Action</th>
                        </tr>
                    </thead>

                    <tbody>

                        <%
                            List<Map<String, String>> activities = (List<Map<String, String>>) request.getAttribute("activities");

                            if (activities != null) {
                                for (Map<String, String> a : activities) {
                        %>
                        <tr>
                            <td><%= a.get("type")%></td>
                            <td><%= a.get("name")%></td>
                            <td><span class="status <%= a.get("statusClass")%>"><%= a.get("status")%></span></td>
                            <td><%= a.get("date")%></td>
                            <td><a href="#">View</a></td>
                        </tr>
                        <%
                            }
                        } else {
                        %>
                        <!-- fallback (demo data) -->
                        <tr><td>Compound</td><td>Copper Sulfate</td><td><span class="status green">Approved</span></td><td>2026-02-01</td><td>View</td></tr>
                        <tr><td>Experiment</td><td>Ferrocene Synthesis</td><td><span class="status yellow">Pending</span></td><td>2026-01-31</td><td>View</td></tr>
                        <%
                            }
                        %>

                    </tbody>
                </table>

            </div>

        </div>
        <%@ include file="footer.jsp" %>
    </body>
</html>
