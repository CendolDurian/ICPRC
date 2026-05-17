<%-- 
    Document   : login
    Created on : 13 May 2026, 1:16:35 pm
    Author     : danis
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
    <head>
        <title>ICPRC Login</title>
        <link rel="stylesheet" href="css/style.css">
    </head>

    <body>

        <div class="login-container">

            <div class="login-box">

                <h2>ICPRC Login</h2>

                <% if (request.getAttribute("error") != null) {%>
                <p class="error">
                    <%= request.getAttribute("error")%>
                </p>
                <% }%>

                <form action="login" method="post">

                    <label>Email</label>
                    <input type="email" name="email" required>

                    <label>Password</label>
                    <input type="password" name="password" required>

                    <button type="submit" class="btn-submit">
                        Login
                    </button>

                </form>

            </div>

        </div>

    </body>
</html>
