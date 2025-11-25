import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Singleton analytics engine that keeps in-memory counts and persists them via DataStorage.
 * Thread-safe updates via synchronized blocks.
 */
public class AnalyticsEngine {
    private final Map<String, Integer> intentCounts = new HashMap<>();
    private final Map<String, Integer> sentimentCounts = new HashMap<>();

    private static final AnalyticsEngine instance = new AnalyticsEngine();

    // word-boundary patterns for safety
    private static final Pattern POSITIVE_PATTERN = Pattern.compile("\\b(good|great|excellent|love|like|awesome|best|happy|glad|wonderful)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern NEGATIVE_PATTERN = Pattern.compile("\\b(bad|terrible|awful|hate|dislike|horrible|worst|angry|sad|upset)\\b", Pattern.CASE_INSENSITIVE);

    private AnalyticsEngine() {
        // load persisted analytics if available
        Map<String, Integer>[] loaded = DataStorage.loadAnalyticsData();
        if (loaded != null) {
            Map<String, Integer> loadedIntents = loaded[0];
            Map<String, Integer> loadedSentiments = loaded[1];
            if (loadedIntents != null) intentCounts.putAll(loadedIntents);
            if (loadedSentiments != null) sentimentCounts.putAll(loadedSentiments);
        }
    }

    public static AnalyticsEngine getInstance() {
        return instance;
    }

    /**
     * Process a message for intent & sentiment counting.
     */
    public void processMessage(Message msg) {
        if (msg == null || msg.getContent() == null) return;
        String content = msg.getContent().trim();
        if (content.isEmpty()) return;

        // Predict intent using MLModelProcessor
        String intent = MLModelProcessor.predictIntent(content);
        // Analyze sentiment using safe word-boundary regex
        String sentiment = analyzeSentiment(content);

        synchronized (this) {
            intentCounts.put(intent, intentCounts.getOrDefault(intent, 0) + 1);
            sentimentCounts.put(sentiment, sentimentCounts.getOrDefault(sentiment, 0) + 1);
            // persist
            DataStorage.saveAnalyticsData(new HashMap<>(intentCounts), new HashMap<>(sentimentCounts));
        }
    }

    private String analyzeSentiment(String content) {
        if (content == null || content.trim().isEmpty()) return "neutral";
        boolean pos = POSITIVE_PATTERN.matcher(content).find();
        boolean neg = NEGATIVE_PATTERN.matcher(content).find();

        if (pos && !neg) return "positive";
        if (neg && !pos) return "negative";
        if (pos && neg) {
            // if both present, decide by counting occurrences
            int posCount = countMatches(POSITIVE_PATTERN, content);
            int negCount = countMatches(NEGATIVE_PATTERN, content);
            if (posCount > negCount) return "positive";
            if (negCount > posCount) return "negative";
        }
        return "neutral";
    }

    private int countMatches(Pattern p, String text) {
        var m = p.matcher(text);
        int c = 0;
        while (m.find()) c++;
        return c;
    }

    public Map<String, Integer> getIntentCounts() {
        synchronized (this) {
            return Collections.unmodifiableMap(new HashMap<>(intentCounts));
        }
    }

    public Map<String, Integer> getSentimentCounts() {
        synchronized (this) {
            return Collections.unmodifiableMap(new HashMap<>(sentimentCounts));
        }
    }
}
