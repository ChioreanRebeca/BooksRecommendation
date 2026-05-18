import org.apache.jena.query.*;
import org.apache.jena.rdf.model.Model;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/books")
public class ListBooksServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Model model = JenaHelper.loadModel(getServletContext());

        String queryString = "PREFIX ex: <" + JenaHelper.NS + "> " +
                "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " +
                "SELECT ?book WHERE { ?book rdf:type ex:Book . }";

        Query query = QueryFactory.create(queryString);
        List<String> books = new ArrayList<>();

        try (QueryExecution qexec = QueryExecutionFactory.create(query, model)) {
            ResultSet results = qexec.execSelect();
            while (results.hasNext()) {
                QuerySolution soln = results.nextSolution();
                String bookUri = soln.getResource("book").getURI();
                books.add(bookUri.replace(JenaHelper.NS, "")); // Just get the name
            }
        }

        req.setAttribute("books", books);
        req.getRequestDispatcher("/books.jsp").forward(req, resp);
    }
}