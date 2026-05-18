import org.apache.jena.rdf.model.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/uploadGraph")
@MultipartConfig
public class GraphServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Part filePart = req.getPart("rdfFile");
        Model model = ModelFactory.createDefaultModel();

        try {
            model.read(filePart.getInputStream(), null, "RDF/XML");

            // Convert Jena Graph to Vis.js JSON
            StringBuilder nodes = new StringBuilder("[");
            StringBuilder edges = new StringBuilder("[");
            Map<String, Integer> nodeMap = new HashMap<>();
            int idCounter = 1;

            StmtIterator iter = model.listStatements();
            while (iter.hasNext()) {
                Statement stmt = iter.nextStatement();
                String subject = stmt.getSubject().getLocalName() != null ? stmt.getSubject().getLocalName() : "Node";
                String predicate = stmt.getPredicate().getLocalName();
                String object = stmt.getObject().isLiteral() ? stmt.getObject().asLiteral().getString() : stmt.getObject().asResource().getLocalName();

                if (!nodeMap.containsKey(subject)) { nodeMap.put(subject, idCounter++); nodes.append("{id:").append(nodeMap.get(subject)).append(", label:'").append(subject).append("'},"); }
                if (!nodeMap.containsKey(object)) { nodeMap.put(object, idCounter++); nodes.append("{id:").append(nodeMap.get(object)).append(", label:'").append(object).append("'},"); }

                edges.append("{from:").append(nodeMap.get(subject)).append(", to:").append(nodeMap.get(object)).append(", label:'").append(predicate).append("'},");
            }
            nodes.append("]"); edges.append("]");

            req.setAttribute("nodes", nodes.toString());
            req.setAttribute("edges", edges.toString());
            req.getRequestDispatcher("/visualize.jsp").forward(req, resp);

        } catch (Exception e) {
            resp.getWriter().println("Error parsing RDF: " + e.getMessage());
        }
    }
}