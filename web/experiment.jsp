<%-- 
    Document   : experiment
    Created on : 21 Apr 2026, 10:23:27 am
    Author     : danis
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ include file="header.jsp" %>
<%@ page import="java.util.List" %>
<%@ page import="dao.CompoundDAO" %>
<%@ page import="model.Compound" %>
<html>
    <head>
        <title>Experiment Module</title>
        <link rel="stylesheet" href="css/style.css">
    </head>

    <body>

        <div class="container">
            <h2>Create Experiment</h2>

            <form action="experiment" method="post" enctype="multipart/form-data">
                <input type="hidden" name="action" value="create"/>

                <!-- Experiment Title -->
                <br><label>Experiment Title</label>
                <input type="text" name="title" required/>

                <!-- Compound -->
                <label>Select Compound</label>
                <select name="compoundId">
                    <%
                        int studentId = 1; // later replace with session
                        CompoundDAO cdao = new CompoundDAO();
                        List<Compound> list = cdao.getAllCompounds(studentId);

                        for (Compound c : list) {
                    %>
                    <option value="<%= c.getCompoundId()%>">
                        <%= c.getName()%>
                    </option>
                    <%
                        }
                    %>
                </select>

                <!-- Steps -->
                <div id="steps">
                    <div class="step-box">
                        <label>Step Description</label>
                        <textarea name="stepDesc[]" placeholder="Describe the step"></textarea>

                        <label>Upload Image</label>
                        <input type="file" name="image0"/>
                    </div>
                </div>

                <!-- Buttons -->
                <button type="button" class="btn-add" onclick="addStep()">+ Add Step</button>
                <button type="submit" class="btn-submit">Submit Experiment</button>
            </form>
        </div>

        <script>
            let stepCount = 1;

            function addStep() {
                let container = document.getElementById("steps");

                let div = document.createElement("div");
                div.className = "step-box";

                div.innerHTML = `
                <label>Step Description</label>
                <textarea name="stepDesc[]"></textarea>

                <label>Upload Image</label>
                <input type="file" name="image${stepCount}"/>
            `;

                container.appendChild(div);
                stepCount++;
            }
        </script>
        <%@ include file="footer.jsp" %>
    </body>
</html>