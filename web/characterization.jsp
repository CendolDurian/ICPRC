<%-- characterization.jsp — Characterization Upload & History --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, model.Characterization, model.Experiment" %>
<%@ include file="header.jsp" %>
<link rel="stylesheet" href="css/style.css">

<%
  List<Experiment> approvedExps = (List<Experiment>) request.getAttribute("approvedExps");
  List<Characterization> charList = (List<Characterization>) request.getAttribute("charList");
  String errorMsg = (String) request.getAttribute("errorMsg");
  String success = request.getParameter("success");
%>

<% if (errorMsg != null) { %>
<div style="background:#fee2e2; border:1px solid #f87171; padding:12px; border-radius:4px; margin-bottom:16px; color:#b91c1c;">
    <strong>Error:</strong> <%= errorMsg %>
</div>
<% } %>
<% if ("1".equals(success)) { %>
<div style="background:#dcfce7; border:1px solid #4ade80; padding:12px; border-radius:4px; margin-bottom:16px; color:#166534;">
    <strong>Success:</strong> Characterization file uploaded and submitted for review.
</div>
<% } %>

<h2>Characterization</h2>
<p style="color:#6b7280;">Upload FTIR, UV-Vis, or melting point data for approved experiments.</p>

<div style="background:#f9fafb; border:1px solid #e5e7eb; padding:20px; border-radius:6px; max-width:540px; margin-bottom:28px;">
    <h3 style="margin-top:0;">Upload New Characterization</h3>

    <%
      boolean hasApproved = approvedExps != null && !approvedExps.isEmpty();
      if (!hasApproved) {
    %>
    <p style="color:#6b7280;">
        You can only upload characterization data for <strong>approved</strong> experiments.
        Submit an experiment first and wait for supervisor approval.
    </p>
    <%
      } else {
    %>
    <form action="CharacterizationServlet" method="post" enctype="multipart/form-data">
        <table cellpadding="7">
            <tr>
                <td>Experiment *</td>
                <td>
                    <select name="experimentId" style="width:308px;" required>
                        <option value="" disabled selected>— Choose an approved experiment —</option>
                        <% for (Experiment exp : approvedExps) { %>
                        <option value="<%= exp.getExperimentId() %>"><%= exp.getTitle() %></option>
                        <% } %>
                    </select>
                </td>
            </tr>
            <tr>
                <td>Type *</td>
                <td>
                    <select name="charType" style="width:308px;" required>
                        <option value="" disabled selected>— Select type —</option>
                        <option value="FTIR">FTIR</option>
                        <option value="UVVIS">UV-Vis</option>
                        <option value="MELTING_POINT">Melting Point</option>
                    </select>
                </td>
            </tr>
            <tr>
                <td>File *</td>
                <td>
                    <input type="file" name="charFile" accept=".pdf,.png,.jpg,.jpeg" required style="width:308px;">
                    <p style="color:#6b7280; font-size:0.9em; margin:4px 0 0;">PDF, PNG, JPG — max 20 MB</p>
                </td>
            </tr>
            <tr>
                <td></td>
                <td>
                    <button type="submit"
                            style="margin-top:8px; background:#2563eb; color:#fff; padding:8px 22px;
                            border:none; border-radius:4px; cursor:pointer; font-size:1em;">
                        Submit for Review
                    </button>
                </td>
            </tr>
        </table>
    </form>
    <% } %>
</div>

<h3>Upload History</h3>
<%
  if (charList == null || charList.isEmpty()) {
%>
<p style="color:#6b7280;">No characterizations uploaded yet.</p>
<%
  } else {
%>
<table border="1" cellpadding="8" cellspacing="0"
       style="border-collapse:collapse; width:100%; max-width:920px;">
    <thead style="background:#dbeafe;">
        <tr>
            <th>Experiment</th>
            <th>Compound</th>
            <th>Type</th>
            <th>File</th>
            <th>Status</th>
            <th>Uploaded</th>
        </tr>
    </thead>
    <tbody>
        <% for (Characterization ch : charList) {
             String typeLabel = ch.getType();
             if ("UVVIS".equals(ch.getType())) typeLabel = "UV-Vis";
             if ("MELTING_POINT".equals(ch.getType())) typeLabel = "Melting Point";

             String statusClass = "yellow";
             if ("APPROVED".equals(ch.getStatus())) statusClass = "green";
             if ("REJECTED".equals(ch.getStatus())) statusClass = "red";
        %>
        <tr>
            <td><%= ch.getExperimentTitle() != null ? ch.getExperimentTitle() : "—" %></td>
            <td><%= ch.getCompoundName() != null ? ch.getCompoundName() : "—" %></td>
            <td><%= typeLabel %></td>
            <td><%= ch.getFileName() != null ? ch.getFileName() : "—" %></td>
            <td><span class="status <%= statusClass %>"><%= ch.getStatus() %></span></td>
            <td><%= ch.getUploadedAt() != null && ch.getUploadedAt().length() >= 10
                    ? ch.getUploadedAt().substring(0, 10) : "—" %></td>
        </tr>
        <% } %>
    </tbody>
</table>
<p style="color:#6b7280; font-size:0.9em;"><%= charList.size() %> record(s) found.</p>
<% } %>

<%@ include file="footer.jsp" %>
