<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<html>
<head><title>Book List</title></head>
<body style="font-family: Arial; padding: 20px;">
    <h2>Available Books</h2>
    <ul>
        <%
           List<String> books = (List<String>) request.getAttribute("books");
           if(books != null) {
               for(String b : books) {
        %>
            <li><a href="bookDetails?id=<%=b%>"><%=b.replace("_", " ")%></a></li>
        <%     }
           }
        %>
    </ul>

    <hr>
    <h3>Exercise 3: Add/Modify Book</h3>
    <form action="manageBook" method="post">
        Book Name: <input type="text" name="bookName" placeholder="e.g. Harry Potter"><br>
        Level: <select name="level">
            <option value="Beginner">Beginner</option>
            <option value="Intermediate">Intermediate</option>
            <option value="Advanced">Advanced</option>
        </select><br>
        Action:
        <input type="radio" name="action" value="ADD" checked> Add
        <input type="radio" name="action" value="MODIFY"> Modify<br>
        <button type="submit">Submit</button>
    </form>
</body>
</html>