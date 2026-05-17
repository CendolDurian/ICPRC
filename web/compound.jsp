<%-- 
    Document   : Compound
    Created on : 21 Apr 2026, 8:39:54 am
    Author     : danis
--%>

<%-- compound.jsp — Compound Management (icprc_new) --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, model.Compound" %>
<%@ include file="header.jsp" %>
<link rel="stylesheet" href="css/style.css">

    <%-- Error / success message --%>
    <%
      String err = (String) request.getAttribute("errorMsg");
      if (err != null) {%>
    <div style="background:#fee2e2; border:1px solid #f87171; padding:12px; border-radius:4px; margin-bottom:16px; color:#b91c1c;">
        <strong>Error:</strong> <%= err%>
    </div>
    <% } %>

    <%-- ── Add Form ── --%>
    <div style="background:#f9fafb; border:1px solid #e5e7eb; padding:20px; border-radius:6px; max-width:540px; margin-bottom:28px;">
        <h3 style="margin-top:0;">Add New Compound</h3>
        <form action="CompoundServlet" method="post">
            <table cellpadding="7">
                <tr>
                    <td>Compound Name *</td>
                    <td><input type="text" name="name" style="width:300px;" required
                               placeholder="e.g., Copper(II) Sulfate Pentahydrate"></td>
                </tr>
                <tr>
                    <td>Chemical Formula *</td>
                    <td><input type="text" name="formula" style="width:300px;" required
                               placeholder="e.g., CuSO4·5H2O"></td>
                </tr>
                <tr>
                    <td>Molecular Weight (g/mol) *</td>
                    <td><input type="number" name="mw" step="0.0001" min="0.0001"
                               style="width:300px;" required placeholder="e.g., 249.68"></td>
                </tr>
                <tr>
                    <td>Physical State</td>
                    <td>
                        <select name="state" style="width:308px;">
                            <option value="Solid">Solid</option>
                            <option value="Liquid">Liquid</option>
                            <option value="Gas">Gas</option>
                            <option value="Aqueous">Aqueous</option>
                        </select>
                    </td>
                </tr>
                <tr>
                    <td></td>
                    <td>
                        <button type="submit"
                                style="margin-top:8px; background:#2563eb; color:#fff; padding:8px 22px;
                                border:none; border-radius:4px; cursor:pointer; font-size:1em;">
                            Save Compound
                        </button>
                    </td>
                </tr>
            </table>
        </form>
    </div>

    <%-- ── List Table ── --%>
    <h3>My Compounds</h3>
    <%
        List<Compound> list = (List<Compound>) request.getAttribute("compoundList");
        if (list == null || list.isEmpty()) {
    %>
    <p style="color:#6b7280;">No compounds recorded yet. Add one above.</p>
    <%
    } else {
    %>
    <table border="1" cellpadding="8" cellspacing="0"
           style="border-collapse:collapse; width:100%; max-width:820px;">
        <thead style="background:#dbeafe;">
            <tr>
                <th>#</th>
                <th>Name</th>
                <th>Formula</th>
                <th>MW (g/mol)</th>
                <th>Physical State</th>
                <th>Action</th>
            </tr>
        </thead>
        <tbody>
            <%
                int i = 1;
                for (Compound c : list) {
            %>
            <tr>
                <td style="text-align:center;"><%= i++%></td>
                <td><%= c.getName()%></td>
                <td><%= c.getFormula()%></td>
                <td style="text-align:right;"><%= c.getMolecularWeight()%></td>
                <td><%= c.getPhysicalState()%></td>
                <td style="text-align:center;">
                    <a href="CompoundServlet?action=delete&id=<%= c.getCompoundId()%>"
                       onclick="return confirm('Delete this compound?');"
                       style="color:#dc2626;">Delete</a>
                </td>
            </tr>
            <%
                }
            %>
        </tbody>
    </table>
    <p style="color:#6b7280; font-size:0.9em;"><%= list.size()%> compound(s) found.</p>
    <%
        }
    %>
</div>

<%@ include file="footer.jsp" %>
