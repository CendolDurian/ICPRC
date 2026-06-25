<%-- repository.jsp — Approved research repository --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, model.RepositoryItem" %>
<%@ include file="header.jsp" %>
<link rel="stylesheet" href="css/style.css">

<%
  List<RepositoryItem> repoList = (List<RepositoryItem>) request.getAttribute("repoList");
  String error = request.getParameter("error");
%>

<% if ("file".equals(error)) { %>
<div style="background:#fee2e2; border:1px solid #f87171; padding:12px; border-radius:4px; margin-bottom:16px; color:#b91c1c;">
    <strong>Error:</strong> File not found on server. It may have been moved or deleted.
</div>
<% } %>

<h2>Research Repository</h2>
<p style="color:#6b7280;">Browse your supervisor-approved experiments and characterization files.</p>

<%
  if (repoList == null || repoList.isEmpty()) {
%>
<p style="color:#6b7280;">No approved records yet. Submit experiments and characterizations, then wait for supervisor approval.</p>
<%
  } else {
%>
<table border="1" cellpadding="8" cellspacing="0"
       style="border-collapse:collapse; width:100%; max-width:960px;">
    <thead style="background:#dbeafe;">
        <tr>
            <th>#</th>
            <th>Type</th>
            <th>Title / Experiment</th>
            <th>Compound</th>
            <th>Detail</th>
            <th>Status</th>
            <th>Date</th>
            <th>Download</th>
        </tr>
    </thead>
    <tbody>
        <%
          int row = 1;
          for (RepositoryItem item : repoList) {
              String typeLabel = "Experiment";
              if ("CHARACTERIZATION".equals(item.getItemType())) {
                  typeLabel = "Characterization";
              }
        %>
        <tr>
            <td style="text-align:center;"><%= row++ %></td>
            <td><%= typeLabel %></td>
            <td><%= item.getTitle() != null ? item.getTitle() : "—" %></td>
            <td><%= item.getCompoundName() != null ? item.getCompoundName() : "—" %></td>
            <td><%= item.getDetail() != null ? item.getDetail() : "—" %></td>
            <td><span class="status green"><%= item.getStatus() %></span></td>
            <td><%= item.getItemDate() != null ? item.getItemDate() : "—" %></td>
            <td style="text-align:center;">
                <% if ("CHARACTERIZATION".equals(item.getItemType())
                        && item.getFileName() != null && !item.getFileName().isEmpty()) { %>
                <a href="RepositoryServlet?action=download&amp;id=<%= item.getItemId() %>">
                    <%= item.getFileName() %>
                </a>
                <% } else { %>
                —
                <% } %>
            </td>
        </tr>
        <% } %>
    </tbody>
</table>
<p style="color:#6b7280; font-size:0.9em;"><%= repoList.size() %> approved record(s) found.</p>
<% } %>

<%@ include file="footer.jsp" %>
