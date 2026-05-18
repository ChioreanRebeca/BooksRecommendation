import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.io.*;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.ContentType;

public class RAGService {

    private static final String CACHE_FILE = "vector_cache.ser";
    private static final String LM_STUDIO_URL = "http://127.0.0.1:1234/v1";
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final List<VectorDocument> vectorDatabase = new ArrayList<>();

    static class VectorDocument implements Serializable {
        String content;
        double[] embedding;
        public VectorDocument(String content, double[] embedding) {
            this.content = content;
            this.embedding = embedding;
        }
    }

    public static void saveCache() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(CACHE_FILE))) {
            oos.writeObject(vectorDatabase);
            System.out.println("=== CACHE SAVED ===");
        } catch (Exception e) {
            System.out.println("=== CACHE SAVE FAILED: " + e.getMessage() + " ===");
        }
    }

    @SuppressWarnings("unchecked")
    public static boolean loadCache() {
        File f = new File(CACHE_FILE);
        if (!f.exists()) return false;
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(f))) {
            List<VectorDocument> cached = (List<VectorDocument>) ois.readObject();
            vectorDatabase.addAll(cached);
            System.out.println("=== CACHE LOADED: " + vectorDatabase.size() + " books ===");
            return true;
        } catch (Exception e) {
            System.out.println("=== CACHE LOAD FAILED: " + e.getMessage() + " ===");
            return false;
        }
    }

    public static void indexBook(String title, String author, String theme, String level) throws Exception {
        String textToEmbed = "Title: " + title + " | Author: " + author + " | Theme: " + theme + " | Level: " + level;
        System.out.println("=== INDEXING BOOK: " + title + " ===");
        double[] embedding = getEmbedding(textToEmbed);
        vectorDatabase.add(new VectorDocument(textToEmbed, embedding));
        System.out.println("=== INDEXED OK: " + title + " | Vector DB size: " + vectorDatabase.size() + " ===");
    }

    public static double[] getEmbedding(String text) throws Exception {
        System.out.println("=== GETTING EMBEDDING FOR: " + text.substring(0, Math.min(50, text.length())) + "... ===");

        JsonObject jsonBody = new JsonObject();
        jsonBody.addProperty("model", "text-embedding-nomic-embed-text-v1.5");
        jsonBody.addProperty("input", text);

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(LM_STUDIO_URL + "/embeddings");
            post.setEntity(new StringEntity(jsonBody.toString(), ContentType.APPLICATION_JSON));

            String responseBody = httpClient.execute(post, response -> {
                System.out.println("=== EMBEDDING STATUS: " + response.getCode() + " ===");
                return EntityUtils.toString(response.getEntity());
            });

            System.out.println("=== EMBEDDING BODY: " + responseBody.substring(0, Math.min(200, responseBody.length())) + "... ===");

            JsonObject jsonResp = JsonParser.parseString(responseBody).getAsJsonObject();
            JsonArray data = jsonResp.getAsJsonArray("data").get(0).getAsJsonObject().getAsJsonArray("embedding");

            double[] embedding = new double[data.size()];
            for (int i = 0; i < data.size(); i++) {
                embedding[i] = data.get(i).getAsDouble();
            }
            System.out.println("=== EMBEDDING VECTOR SIZE: " + embedding.length + " ===");
            return embedding;
        }
    }

    private static double cosineSimilarity(double[] vectorA, double[] vectorB) {
        double dotProduct = 0.0, normA = 0.0, normB = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += Math.pow(vectorA[i], 2);
            normB += Math.pow(vectorB[i], 2);
        }
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public static String retrieveContext(String query) throws Exception {
        System.out.println("=== RETRIEVING CONTEXT FOR: " + query + " ===");
        System.out.println("=== VECTOR DB SIZE: " + vectorDatabase.size() + " ===");

        if (vectorDatabase.isEmpty()) {
            System.out.println("=== WARNING: VECTOR DB IS EMPTY! ===");
            return "No data in Vector DB.";
        }

        double[] queryEmbedding = getEmbedding(query);

        vectorDatabase.sort((a, b) -> Double.compare(
                cosineSimilarity(queryEmbedding, b.embedding),
                cosineSimilarity(queryEmbedding, a.embedding)
        ));

        StringBuilder context = new StringBuilder();
        for (int i = 0; i < Math.min(2, vectorDatabase.size()); i++) {
            context.append(vectorDatabase.get(i).content).append("\n");
        }
        System.out.println("=== CONTEXT RETRIEVED ===\n" + context.toString());
        return context.toString();
    }

    public static String generateChatResponse(String userMessage) throws Exception {
        System.out.println("=== GENERATE CHAT RESPONSE FOR: " + userMessage + " ===");

        String retrievedContext = retrieveContext(userMessage);

        String systemPrompt = "You are a helpful bookstore AI assistant. Answer the user's question using ONLY the context provided below. " +
                "Do not use outside knowledge. If the context doesn't contain the answer, say 'I don't know based on my database'.\n\n" +
                "CONTEXT:\n" + retrievedContext;

        JsonArray messages = new JsonArray();
        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content", systemPrompt);
        messages.add(systemMsg);

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userMessage);
        messages.add(userMsg);

        JsonObject jsonBody = new JsonObject();
        jsonBody.addProperty("model", "tinyllama-1.1b-chat-v1.0");
        jsonBody.addProperty("temperature", 0.3);
        jsonBody.add("messages", messages);

        System.out.println("=== SENDING TO LM STUDIO ===");

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(LM_STUDIO_URL + "/chat/completions");
            post.setEntity(new StringEntity(jsonBody.toString(), ContentType.APPLICATION_JSON));

            String responseBody = httpClient.execute(post, response -> {
                System.out.println("=== CHAT STATUS: " + response.getCode() + " ===");
                return EntityUtils.toString(response.getEntity());
            });

            System.out.println("=== LM STUDIO RAW RESPONSE: " + responseBody + " ===");

            JsonObject jsonResp = JsonParser.parseString(responseBody).getAsJsonObject();
            String reply = jsonResp.getAsJsonArray("choices").get(0).getAsJsonObject()
                    .getAsJsonObject("message").get("content").getAsString();

            System.out.println("=== FINAL REPLY: " + reply + " ===");
            return reply;
        }
    }
}