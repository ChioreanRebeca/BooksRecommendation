import org.apache.jena.query.*;
import org.apache.jena.rdf.model.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet(urlPatterns = {"/books", "/bookDetails", "/manageBook"})
public class AppControllerServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        Model model = JenaHelper.loadModel(getServletContext());

        if ("/books".equals(path)) {
            // Fetch all books for the list AND the dropdown menu
            String qs = "PREFIX ex: <" + JenaHelper.NS + "> PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " +
                    "SELECT ?book WHERE { ?book rdf:type ex:Book . }";
            List<String> books = new ArrayList<>();
            try (QueryExecution qe = QueryExecutionFactory.create(qs, model)) {
                ResultSet results = qe.execSelect();
                while (results.hasNext()) {
                    books.add(results.next().getResource("book").getLocalName());
                }
            }
            req.setAttribute("books", books);
            req.getRequestDispatcher("/books.jsp").forward(req, resp);

        } else if ("/bookDetails".equals(path)) {
            String bookId = req.getParameter("id");
            Resource bookRes = model.getResource(JenaHelper.NS + bookId);

            List<String> themes = new ArrayList<>();
            StmtIterator iter = bookRes.listProperties(model.getProperty(JenaHelper.NS + "hasTheme"));
            while(iter.hasNext()) themes.add(iter.next().getObject().toString());

            String level = bookRes.getProperty(model.getProperty(JenaHelper.NS + "suitableFor")).getString();

            req.setAttribute("name", bookId.replace("_", " "));
            req.setAttribute("level", level);
            req.setAttribute("themes", themes);
            req.getRequestDispatcher("/book_details.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        Model model = JenaHelper.loadModel(getServletContext());

        Property typeProp = model.createProperty("http://www.w3.org/1999/02/22-rdf-syntax-ns#type");
        Property bookClass = model.createProperty(JenaHelper.NS + "Book");
        Property suitableForProp = model.createProperty(JenaHelper.NS + "suitableFor");
        Property hasThemeProp = model.createProperty(JenaHelper.NS + "hasTheme");

        if ("ADD".equals(action)) {
            // Check for null before replacing spaces
            String rawBookName = req.getParameter("bookName");
            if (rawBookName != null && !rawBookName.trim().isEmpty()) {
                String bookName = rawBookName.replace(" ", "_");
                String level = req.getParameter("level");
                String[] themes = req.getParameterValues("themes");

                Resource bookRes = model.createResource(JenaHelper.NS + bookName);
                bookRes.addProperty(typeProp, bookClass);
                bookRes.addProperty(suitableForProp, level);

                if (themes != null) {
                    for (String theme : themes) {
                        bookRes.addProperty(hasThemeProp, theme);
                    }
                }
            }
        }
        else if ("MODIFY".equals(action)) {
            String targetBookId = req.getParameter("targetBookId");
            String rawNewTitle = req.getParameter("newTitle");
            String newLevel = req.getParameter("newLevel");
            String[] newThemes = req.getParameterValues("newThemes");


            String newTitle = (rawNewTitle != null && !rawNewTitle.trim().isEmpty()) ? rawNewTitle.replace(" ", "_") : null;

            if (targetBookId != null && !targetBookId.isEmpty()) {
                Resource oldBook = model.getResource(JenaHelper.NS + targetBookId);
                Resource activeBook = oldBook;


                if (newTitle != null && !newTitle.equals(targetBookId)) {
                    activeBook = model.createResource(JenaHelper.NS + newTitle);


                    StmtIterator iter = oldBook.listProperties();
                    while (iter.hasNext()) {
                        Statement stmt = iter.nextStatement();
                        activeBook.addProperty(stmt.getPredicate(), stmt.getObject());
                    }

                    model.removeAll(oldBook, null, null);
                }


                if (newLevel != null && !newLevel.isEmpty()) {
                    model.removeAll(activeBook, suitableForProp, null);
                    activeBook.addProperty(suitableForProp, newLevel);
                }


                if (newThemes != null && newThemes.length > 0) {
                    model.removeAll(activeBook, hasThemeProp, null); // Clear old themes
                    for (String theme : newThemes) {
                        activeBook.addProperty(hasThemeProp, theme);
                    }
                }
            }
        }

        JenaHelper.saveModel(model, getServletContext());
        resp.sendRedirect("books"); // Refresh the page to show updates
    }
}