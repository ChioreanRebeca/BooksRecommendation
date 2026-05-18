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
            // EXERCISE 4: LIST BOOKS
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
            // EXERCISE 4: DEDICATED BOOK PAGE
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
        // EXERCISE 3: ADD OR MODIFY A BOOK
        String action = req.getParameter("action");
        String bookName = req.getParameter("bookName").replace(" ", "_");
        String level = req.getParameter("level");

        Model model = JenaHelper.loadModel(getServletContext());
        Resource bookRes = model.createResource(JenaHelper.NS + bookName);
        Property typeProp = model.createProperty("http://www.w3.org/1999/02/22-rdf-syntax-ns#type");
        Property bookClass = model.createProperty(JenaHelper.NS + "Book");
        Property suitableForProp = model.createProperty(JenaHelper.NS + "suitableFor");

        if ("ADD".equals(action)) {
            bookRes.addProperty(typeProp, bookClass);
            bookRes.addProperty(suitableForProp, level);
            bookRes.addProperty(model.createProperty(JenaHelper.NS + "hasTheme"), "Fantasy"); // Default theme
        } else if ("MODIFY".equals(action)) {
            model.removeAll(bookRes, suitableForProp, null);
            bookRes.addProperty(suitableForProp, level);
        }

        JenaHelper.saveModel(model, getServletContext());
        resp.sendRedirect("books");
    }
}