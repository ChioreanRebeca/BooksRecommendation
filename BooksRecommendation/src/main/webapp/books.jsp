<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<html>
<head><title>Book Recommender</title></head>
<body style="font-family: Arial, sans-serif; padding: 20px; background-color: #FAEEE7;">

    <div style="background: white; padding: 20px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); margin-bottom: 20px;">
        <h2 style="color: #FF8BA7;">Exercise 4: Available Books</h2>
        <ul>
            <%
               List<String> books = (List<String>) request.getAttribute("books");
               if(books != null) { for(String b : books) {
            %>
                <li><a href="bookDetails?id=<%=b%>" style="color: #333; font-weight: bold;"><%=b.replace("_", " ")%></a></li>
            <% } } %>
        </ul>
    </div>

    <div style="background: white; padding: 20px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); margin-bottom: 20px;">
        <h2 style="color: #FF8BA7;">Exercise 3: Add/Modify Book</h2>
        <form action="manageBook" method="post">
            Book URI Name: <input type="text" name="bookName" placeholder="Harry_Potter" required><br><br>
            Level: <select name="level">
                <option value="Beginner">Beginner</option>
                <option value="Intermediate">Intermediate</option>
                <option value="Advanced">Advanced</option>
            </select><br><br>
            Action:
            <input type="radio" name="action" value="ADD" checked> Add New
            <input type="radio" name="action" value="MODIFY"> Modify Existing<br><br>
            <button type="submit" style="background:#FF8BA7; color:white; border:none; padding:10px; cursor:pointer;">Submit Data</button>
        </form>
    </div>

    <div style="background: white; padding: 20px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1);">
        <h2 style="color: #FF8BA7;">Exercise 2: Visualize RDF Graph</h2>
        <form action="uploadGraph" method="post" enctype="multipart/form-data">
            Select your <b>books.rdf</b> file: <input type="file" name="rdfFile" required><br><br>
            <button type="submit" style="background:#2e7d32; color:white; border:none; padding:10px; cursor:pointer;">Upload & Visualize</button>
        </form>
    </div>

</body>
</html>