import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;
import com.google.gson.*;
import org.apache.jena.query.*;
import org.apache.jena.rdf.model.*;

@WebServlet("/chatbot")
public class ChatbotServlet extends HttpServlet {

    @Override
    public void init() throws ServletException {
        System.out.println("=== SERVLET INIT STARTING ===");

        // Run indexing in background so Tomcat doesn't timeout
        Thread backgroundThread = new Thread(() -> {
            try {
                if (RAGService.loadCache()) {
                    System.out.println("=== SKIPPING INDEXING, LOADED FROM CACHE ===");
                    return;
                }

                System.out.println("Initializing Vector DB from books.rdf...");

                Model model = JenaHelper.loadModel(getServletContext());

                String qs = "PREFIX ex: <" + JenaHelper.NS + "> " +
                        "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " +
                        "SELECT ?book WHERE { ?book rdf:type ex:Book . }";

                try (QueryExecution qe = QueryExecutionFactory.create(qs, model)) {
                    ResultSet results = qe.execSelect();

                    while (results.hasNext()) {
                        Resource bookRes = results.next().getResource("book");

                        String title = bookRes.getLocalName();
                        if (title == null || title.isEmpty()) continue;
                        title = title.replace("_", " ");

                        Statement levelStmt = bookRes.getProperty(model.getProperty(JenaHelper.NS + "suitableFor"));
                        String level = "Unknown";
                        if (levelStmt != null) {
                            level = levelStmt.getObject().isLiteral() ? levelStmt.getString() : levelStmt.getObject().asResource().getLocalName();
                        }

                        List<String> themes = new ArrayList<>();
                        StmtIterator themeIter = bookRes.listProperties(model.getProperty(JenaHelper.NS + "hasTheme"));
                        while (themeIter.hasNext()) {
                            Statement tStmt = themeIter.nextStatement();
                            themes.add(tStmt.getObject().isLiteral() ? tStmt.getString() : tStmt.getObject().asResource().getLocalName());
                        }
                        String themeStr = themes.isEmpty() ? "None" : String.join(", ", themes);

                        Statement authorStmt = bookRes.getProperty(model.getProperty(JenaHelper.NS + "hasAuthor"));
                        String author = "Unknown";
                        if (authorStmt != null) {
                            author = authorStmt.getObject().isLiteral() ? authorStmt.getString() : authorStmt.getObject().asResource().getLocalName();
                        } else {
                            if (title.equalsIgnoreCase("Harry Potter")) author = "Gigel";
                            else if (title.equalsIgnoreCase("Dune")) author = "Frank Herbert";
                            else if (title.equalsIgnoreCase("The Silent Patient")) author = "Alex Michaelides";
                        }

                        RAGService.indexBook(title, author, themeStr, level);
                    }
                }

                RAGService.saveCache();
                System.out.println("=== Vector DB Ready & Populated! ===");

            } catch (Exception e) {
                System.err.println("=== BACKGROUND INDEXING FAILED: " + e.getMessage() + " ===");
                e.printStackTrace();
            }
        });

        backgroundThread.setDaemon(true);
        backgroundThread.start();
        System.out.println("=== INIT DONE, INDEXING RUNNING IN BACKGROUND ===");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            JsonObject requestBody = JsonParser.parseReader(req.getReader()).getAsJsonObject();
            String userMessage = requestBody.get("message").getAsString();

            String llmResponse = RAGService.generateChatResponse(userMessage);

            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("reply", llmResponse);
            resp.getWriter().write(jsonResponse.toString());

        } catch (Exception e) {
            e.printStackTrace();
            JsonObject err = new JsonObject();
            err.addProperty("reply", "Sorry, the AI Server (LMStudio) is not running or encountered an error. Please check your console logs.");
            resp.getWriter().write(err.toString());
        }
    }
}