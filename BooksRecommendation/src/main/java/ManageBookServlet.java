import org.apache.jena.rdf.model.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/manageBook")
public class ManageBookServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        String bookName = req.getParameter("bookName").replace(" ", "_");
        String level = req.getParameter("level");

        Model model = JenaHelper.loadModel(getServletContext());
        Resource bookRes = model.createResource(JenaHelper.NS + bookName);
        Property typeProp = model.createProperty("http://www.w3.org/1999/02/22-rdf-syntax-ns#type");
        Property bookClass = model.createProperty(JenaHelper.NS + "Book");
        Property suitableForProp = model.createProperty(JenaHelper.NS + "suitableFor");

        if ("ADD".equals(action)) {
            // Add Harry Potter
            bookRes.addProperty(typeProp, bookClass);
            bookRes.addProperty(suitableForProp, level);
            bookRes.addProperty(model.createProperty(JenaHelper.NS + "hasTheme"), "Fantasy");
        } else if ("MODIFY".equals(action)) {
            // Change reading level of Hunger Games
            model.removeAll(bookRes, suitableForProp, null); // Remove old level
            bookRes.addProperty(suitableForProp, level);     // Add new level
        }

        JenaHelper.saveModel(model, getServletContext());
        resp.sendRedirect("books");
    }
}