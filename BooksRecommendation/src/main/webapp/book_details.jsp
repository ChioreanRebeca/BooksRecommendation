<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<html>
<body style="font-family: Arial; padding: 20px; text-align: center; background-color: #FAEEE7;">
    <div style="background: white; padding: 30px; border-radius: 8px; display: inline-block; box-shadow: 0 4px 8px rgba(0,0,0,0.1);">
        <h1 style="color: #FF8BA7;"><%= request.getAttribute("name") %></h1>
        <p><b>Suitable For:</b> <%= request.getAttribute("level") %></p>
        <p><b>Themes:</b></p>
        <ul style="text-align: left;">
            <% for(String t : (List<String>)request.getAttribute("themes")) { %>
                <li><%= t %></li>
            <% } %>
        </ul>
        <br><a href="books" style="color: #FF8BA7;">&larr; Back to List</a>
    </div>
    <jsp:include page="chat.jsp" />
</body>
</html>