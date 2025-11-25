import java.util.*;

/**
 * Lightweight NLP helpers:
 * - tokenize: simple whitespace tokenizer
 * - extractEntities: basic recognizers for numbers, email, date, time
 * - predictIntent: simple, reliable regex & heuristics (no heavy NLP libs)
 */
public class MLModelProcessor {

    // Simple whitespace tokenizer
    public static List<String> tokenize(String text) {
        if (text == null) return Collections.emptyList();
        String[] parts = text.trim().split("\\s+");
        return Arrays.asList(parts);
    }

    // Basic entity extraction
    public Map<String, String> extractEntities(List<String> tokens) {
        Map<String, String> entities = new HashMap<>();
        if (tokens == null) return entities;

        for (String t : tokens) {
            if (t == null) continue;
            String clean = t.trim();
            if (clean.matches("\\d+")) {
                entities.putIfAbsent("number", clean);
            } else if (clean.matches("[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,6}")) {
                entities.putIfAbsent("email", clean);
            } else if (clean.matches("\\d{4}-\\d{2}-\\d{2}") || clean.matches("\\d{2}/\\d{2}/\\d{4}")) {
                entities.putIfAbsent("date", clean);
            } else if (clean.matches("\\d{1,2}:\\d{2}")) {
                entities.putIfAbsent("time", clean);
            }
        }
        return entities;
    }

    // Enhanced but simple intent prediction
    public static String predictIntent(String message) {
        if (message == null) return "unknown";
        String m = message.trim().toLowerCase();

        // SPECIAL: Casual greeting check
        if (m.matches(".*\\bhow are you\\b.*"))
            return "casual_greeting";

        // STRICT math triggers (no more “what is X” causing math)
        if (m.matches(".*\\b(calculate|compute|solve|evaluate)\\b.*"))
            return "math";

        // “what is …” → math ONLY if contains numbers/operators
        if (m.matches(".*\\bwhat is\\b.*") && isMathExpression(m))
            return "math";

        // Pure mathematical pattern
        if (isMathExpression(m))
            return "math";

        // Greetings
        if (m.matches(".*\\b(hi|hello|hey|greetings|good morning|good afternoon|good evening)\\b.*"))
            return "greeting";

        // Goodbye
        if (m.matches(".*\\b(bye|goodbye|see you|farewell|take care|cya)\\b.*"))
            return "goodbye";

        // Help
        if (m.matches(".*\\b(help|assist|support|guide|how do i|how to)\\b.*"))
            return "help";

        // Question intent
        if (m.endsWith("?") || m.matches(".*\\b(what|who|when|where|why|how)\\b.*"))
            return "question";

        // Info request
        if (m.matches(".*\\b(tell me|explain|describe|define)\\b.*"))
            return "information";

        // Commands
        if (m.matches(".*\\b(do|make|create|show|display|open|delete)\\b.*"))
            return "command";

        return "unknown";
    }

    // Lightweight math expression check (safe)
    private static boolean isMathExpression(String message) {
        if (message == null) return false;

        String cleaned = message.replaceAll("\\s+", "");

        // needs at least 1 number & 1 operator
        if (!cleaned.matches(".*\\d.*") || !cleaned.matches(".*[+\\-*/^%].*"))
            return false;

        // Ensure expression structure
        return cleaned.matches(".*\\d.*[+\\-*/^%].*\\d.*");
    }
}
