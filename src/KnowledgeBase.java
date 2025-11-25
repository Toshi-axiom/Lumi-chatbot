import java.util.HashMap;
import java.util.Map;

/**
 * Small built-in knowledge base for quick factual answers.
 * Matches if the question contains a known key phrase.
 */
public class KnowledgeBase {

    private static final Map<String, String> data = new HashMap<>();

    static {
        // Geography
        data.put("capital of india", "The capital of India is New Delhi 🇮🇳.");
        data.put("capital of usa", "The capital of the USA is Washington, D.C.");
        data.put("capital of japan", "The capital of Japan is Tokyo.");

        // People (as of 2024; update when needed)
        data.put("prime minister of india", "The Prime Minister of India is Narendra Modi (as of 2024).");
        data.put("president of india", "The President of India is Droupadi Murmu (as of 2024).");

        // Space
        data.put("biggest planet", "The biggest planet in our solar system is Jupiter.");
        data.put("distance between earth and moon", "Approximately 384,400 kilometers.");

        // Tech
        data.put("what is ai", "AI (artificial intelligence) is the simulation of human intelligence in machines.");
        data.put("what is java", "Java is a high-level, object-oriented programming language used for many applications.");

        // Misc
        data.put("who are you", "I'm Lumi ✨ — your AI assistant!");
        data.put("what is your name", "My name is Lumi! Nice to meet you 😊");
        data.put("how old are you", "I'm timeless — but always learning!");
    }

    /**
     * Lookup a user question; returns a matching answer if any key is contained in the question.
     * Case-insensitive.
     */
    public static String lookup(String question) {
        if (question == null) return null;
        String q = question.toLowerCase().trim();
        for (String key : data.keySet()) {
            if (q.contains(key)) {
                return data.get(key);
            }
        }
        return null; // no match found
    }
}
