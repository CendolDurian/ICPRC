<%-- studentDashboard.jsp — Student overview --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<%@ include file="header.jsp" %>
<link rel="stylesheet" href="css/style.css">

<%
  int totalCompounds = request.getAttribute("totalCompounds") != null
          ? (Integer) request.getAttribute("totalCompounds") : 0;
  int pendingExp = request.getAttribute("pendingExp") != null
          ? (Integer) request.getAttribute("pendingExp") : 0;
  int approved = request.getAttribute("approved") != null
          ? (Integer) request.getAttribute("approved") : 0;
  int totalChar = request.getAttribute("totalChar") != null
          ? (Integer) request.getAttribute("totalChar") : 0;
  List<Map<String, String>> activities = (List<Map<String, String>>) request.getAttribute("activities");
%>

<h2>Dashboard</h2>
<p style="color:#6b7280;">Welcome back! Here's an overview of your research activity.</p>

<div class="grid">
    <div class="card blue">
        Total Compounds: <%= totalCompounds %>
    </div>
    <div class="card yellow">
        Pending Experiments: <%= pendingExp %>
    </div>
    <div class="card green">
        Approved Experiments: <%= approved %>
    </div>
    <div class="card purple">
        Characterizations: <%= totalChar %>
    </div>
</div>

<div class="table-container">
    <h3>Recent Activity</h3>
    <table border="1" cellpadding="8" cellspacing="0"
           style="border-collapse:collapse; width:100%;">
        <thead style="background:#dbeafe;">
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
              if (activities == null || activities.isEmpty()) {
            %>
            <tr>
                <td colspan="5" style="color:#6b7280;">No recent activity yet.</td>
            </tr>
            <%
              } else {
                for (Map<String, String> a : activities) {
            %>
            <tr>
                <td><%= a.get("type") %></td>
                <td><%= a.get("name") %></td>
                <td><span class="status <%= a.get("statusClass") %>"><%= a.get("status") %></span></td>
                <td><%= a.get("date") %></td>
                <td><a href="<%= a.get("link") %>">View</a></td>
            </tr>
            <%
                }
              }
            %>
        </tbody>
    </table>
</div>

<%@ include file="footer.jsp" %>
