import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import javax.servlet.ServletContext;
import java.io.*;

public class JenaHelper {

    public static final String NS = "http://example.org/bookrec#";

    public static Model loadModel(ServletContext context) {
        Model model = ModelFactory.createDefaultModel();
        String path = context.getRealPath("/WEB-INF/books.rdf");
        try (InputStream in = new FileInputStream(path)) {
            model.read(in, null, "RDF/XML");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }

    public static void saveModel(Model model, ServletContext context) {
        String path = context.getRealPath("/WEB-INF/books.rdf");
        try (OutputStream out = new FileOutputStream(path)) {
            model.write(out, "RDF/XML");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
