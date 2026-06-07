<%-- experiment.jsp — Experiment Management --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, model.Compound, model.Experiment" %>
<%@ include file="header.jsp" %>
<link rel="stylesheet" href="css/style.css">

<%
  List<Compound> compoundList = (List<Compound>) request.getAttribute("compoundList");
  List<Experiment> expList = (List<Experiment>) request.getAttribute("expList");
  String errorMsg = (String) request.getAttribute("errorMsg");
  String success = request.getParameter("success");
  String submitted = request.getParameter("submitted");
  boolean hasCompounds = compoundList != null && !compoundList.isEmpty();
%>

<% if (errorMsg != null) { %>
<div style="background:#fee2e2; border:1px solid #f87171; padding:12px; border-radius:4px; margin-bottom:16px; color:#b91c1c;">
    <strong>Error:</strong> <%= errorMsg %>
</div>
<% } %>
<% if ("1".equals(success)) { %>
<div style="background:#dcfce7; border:1px solid #4ade80; padding:12px; border-radius:4px; margin-bottom:16px; color:#166534;">
    <strong>Success:</strong> Experiment saved as draft.
</div>
<% } %>
<% if ("1".equals(submitted)) { %>
<div style="background:#dcfce7; border:1px solid #4ade80; padding:12px; border-radius:4px; margin-bottom:16px; color:#166534;">
    <strong>Success:</strong> Experiment submitted for supervisor review.
</div>
<% } %>

<h2>Experiment Management</h2>
<p style="color:#6b7280;">Create experiments with steps and images, then submit for approval.</p>

<div style="background:#f9fafb; border:1px solid #e5e7eb; padding:20px; border-radius:6px; max-width:640px; margin-bottom:28px;">
    <h3 style="margin-top:0;">Create Experiment</h3>

    <% if (!hasCompounds) { %>
    <p style="color:#6b7280;">
        Add at least one compound in <a href="CompoundServlet">Compound Management</a> before creating an experiment.
    </p>
    <% } else { %>
    <form action="ExperimentServlet" method="post" enctype="multipart/form-data">
        <input type="hidden" name="action" value="create"/>
        <table cellpadding="7">
            <tr>
                <td>Experiment Title *</td>
                <td>
                    <input type="text" name="title" style="width:400px;" required
                           placeholder="e.g., Synthesis of Ferrocene">
                </td>
            </tr>
            <tr>
                <td>Compound *</td>
                <td>
                    <select name="compoundId" style="width:408px;" required>
                        <option value="" disabled selected>— Select compound —</option>
                        <% for (Compound c : compoundList) { %>
                        <option value="<%= c.getCompoundId() %>"><%= c.getName() %></option>
                        <% } %>
                    </select>
                </td>
            </tr>
        </table>

        <h4 style="margin:18px 0 10px;">Procedure Steps</h4>
        <div id="steps">
            <div class="step-box">
                <label>Step 1 — Description *</label>
                <textarea name="stepDesc[]" rows="3" style="width:100%;" required
                          placeholder="Describe what to do in this step"></textarea>
                <label style="margin-top:10px;">Image</label>
                <input type="file" name="image0" accept=".png,.jpg,.jpeg,.gif,.pdf"/>
            </div>
        </div>

        <button type="button" onclick="addStep()"
                style="margin-top:12px; background:#3498db; color:#fff; padding:8px 16px;
                border:none; border-radius:4px; cursor:pointer;">
            + Add Step
        </button>
        <button type="submit"
                style="margin-top:12px; margin-left:8px; background:#2563eb; color:#fff; padding:8px 22px;
                border:none; border-radius:4px; cursor:pointer; font-size:1em;">
            Save as Draft
        </button>
    </form>
    <% } %>
</div>

<h3>My Experiments</h3>
<%
  if (expList == null || expList.isEmpty()) {
%>
<p style="color:#6b7280;">No experiments recorded yet.</p>
<%
  } else {
%>
<table border="1" cellpadding="8" cellspacing="0"
       style="border-collapse:collapse; width:100%; max-width:920px;">
    <thead style="background:#dbeafe;">
        <tr>
            <th>#</th>
            <th>Title</th>
            <th>Compound</th>
            <th>Status</th>
            <th>Action</th>
        </tr>
    </thead>
    <tbody>
        <%
          int row = 1;
          for (Experiment e : expList) {
              String statusClass = "gray";
              if ("APPROVED".equals(e.getStatus())) statusClass = "green";
              else if ("DRAFT".equals(e.getStatus())) statusClass = "yellow";
              else if ("SUBMITTED".equals(e.getStatus())) statusClass = "yellow";
              else if ("REJECTED".equals(e.getStatus())) statusClass = "red";
        %>
        <tr>
            <td style="text-align:center;"><%= row++ %></td>
            <td><%= e.getTitle() %></td>
            <td><%= e.getCompoundName() != null ? e.getCompoundName() : "—" %></td>
            <td><span class="status <%= statusClass %>"><%= e.getStatus() %></span></td>
            <td style="text-align:center;">
                <% if ("DRAFT".equals(e.getStatus())) { %>
                <form action="ExperimentServlet" method="post" style="display:inline; margin:0;">
                    <input type="hidden" name="action" value="submit"/>
                    <input type="hidden" name="expId" value="<%= e.getExperimentId() %>"/>
                    <button type="submit"
                            onclick="return confirm('Submit this experiment for review?');"
                            style="background:#16a34a; color:#fff; padding:6px 14px; border:none;
                            border-radius:4px; cursor:pointer;">
                        Submit
                    </button>
                </form>
                <% } else { %>
                —
                <% } %>
            </td>
        </tr>
        <% } %>
    </tbody>
</table>
<p style="color:#6b7280; font-size:0.9em;"><%= expList.size() %> experiment(s) found.</p>
<% } %>

<script>
    function addStep() {
        const container = document.getElementById("steps");
        const index = container.children.length;
        const div = document.createElement("div");
        div.className = "step-box";
        div.innerHTML =
            '<label>Step ' + (index + 1) + ' — Description *</label>' +
            '<textarea name="stepDesc[]" rows="3" style="width:100%;" required placeholder="Describe this step"></textarea>' +
            '<label style="margin-top:10px;">Image (optional)</label>' +
            '<input type="file" name="image' + index + '" accept=".png,.jpg,.jpeg,.gif,.pdf"/>';
        container.appendChild(div);
    }
</script>

<%@ include file="footer.jsp" %>
