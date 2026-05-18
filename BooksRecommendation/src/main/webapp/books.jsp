<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<html>
<head><title>Book Recommender</title></head>

<body style="font-family: Arial, sans-serif; padding: 20px; background-color: #FAEEE7; display: flex; flex-direction: column; gap: 20px;">

    <div style="background: white; padding: 20px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1);">
        <h2 style="color: #FF8BA7; margin-top: 0;">Available Books</h2>
        <ul>
            <%
               List<String> books = (List<String>) request.getAttribute("books");
               if(books != null) { for(String b : books) {
            %>
                <li><a href="bookDetails?id=<%=b%>" style="color: #333; font-weight: bold; text-decoration: none;"><%=b.replace("_", " ")%></a></li>
            <% } } %>
        </ul>
    </div>

    <div style="display: flex; gap: 20px;">
        <div style="background: white; padding: 20px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); flex: 1;">
            <h2 style="color: #2e7d32; margin-top: 0;">Add New Book</h2>
            <form action="manageBook" method="post">
                <input type="hidden" name="action" value="ADD">
                <p><b>Title:</b> <input type="text" name="bookName" placeholder="e.g. Harry Potter" required style="width:100%; padding:8px;"></p>
                <p><b>Reading Level:</b>
                    <select name="level" style="width:100%; padding:8px;">
                        <option value="Beginner">Beginner</option>
                        <option value="Intermediate">Intermediate</option>
                        <option value="Advanced">Advanced</option>
                    </select>
                </p>
                <p><b>Themes / Categories:</b><br>
                    <input type="checkbox" name="themes" value="Science Fiction"> Science Fiction<br>
                    <input type="checkbox" name="themes" value="Fantasy"> Fantasy<br>
                    <input type="checkbox" name="themes" value="Mystery"> Mystery<br>
                    <input type="checkbox" name="themes" value="Murder"> Murder
                </p>
                <button type="submit" style="background:#2e7d32; color:white; border:none; padding:10px 15px; cursor:pointer; border-radius: 4px; width: 100%;">Add Book</button>
            </form>
        </div>

        <div style="background: white; padding: 20px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); flex: 1;">
            <h2 style="color: #FF8BA7; margin-top: 0;">Modify Existing Book</h2>
            <form action="manageBook" method="post">
                <input type="hidden" name="action" value="MODIFY">

                <p><b>Select Book to Modify:</b>
                    <select name="targetBookId" required style="width:100%; padding:8px; background: #FFF3F5;">
                        <option value="" disabled selected>-- Select a Book --</option>
                        <% if(books != null) { for(String b : books) { %>
                            <option value="<%=b%>"><%=b.replace("_", " ")%></option>
                        <% } } %>
                    </select>
                </p>

                <p><b>New Title:</b> <input type="text" name="newTitle" placeholder="Leave blank to keep current title" style="width:100%; padding:8px;"></p>

                <p><b>New Reading Level:</b>
                    <select name="newLevel" style="width:100%; padding:8px;">
                        <option value="Beginner">Beginner</option>
                        <option value="Intermediate">Intermediate</option>
                        <option value="Advanced">Advanced</option>
                    </select>
                </p>

                <p><b>New Themes / Categories:</b><br>
                    <input type="checkbox" name="newThemes" value="Science Fiction"> Science Fiction<br>
                    <input type="checkbox" name="newThemes" value="Fantasy"> Fantasy<br>
                    <input type="checkbox" name="newThemes" value="Mystery"> Mystery<br>
                    <input type="checkbox" name="newThemes" value="Murder"> Murder
                </p>
                <button type="submit" style="background:#FF8BA7; color:white; border:none; padding:10px 15px; cursor:pointer; border-radius: 4px; width: 100%;">Update Book Data</button>
            </form>
        </div>
    </div>

    <div style="background: white; padding: 20px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1);">
        <h2 style="color: #FF8BA7; margin-top: 0;">Exercise 2: Visualize RDF Graph</h2>
        <form action="uploadGraph" method="post" enctype="multipart/form-data">
            Select your <b>books.rdf</b> file: <input type="file" name="rdfFile" required><br><br>
            <button type="submit" style="background:#333; color:white; border:none; padding:10px 15px; cursor:pointer; border-radius: 4px;">Upload & Visualize</button>
        </form>
    </div>
<jsp:include page="chat.jsp" />
</body>
</html>