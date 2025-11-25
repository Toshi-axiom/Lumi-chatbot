import java.io.*;
import java.util.*;

/**
 * Simple file-based data storage for conversations and analytics.
 * Conversations are serialized to conversations.dat.
 * Analytics saved in analytics.txt as key:value lines. Loading supported.
 */
public class DataStorage {

    private static final String CONVERSATIONS_FILE = "conversations.dat";
    private static final String ANALYTICS_FILE = "analytics.txt";

    // load conversations (returns null on failure)
    @SuppressWarnings("unchecked")
    public static List<Conversation> loadConversations() {
        File f = new File(CONVERSATIONS_FILE);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof List) {
                return (List<Conversation>) obj;
            }
        } catch (Exception e) {
            System.err.println("Warning: could not read conversations file: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    // save conversations (overwrites)
    public static void saveConversations(List<Conversation> conversations) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(CONVERSATIONS_FILE))) {
            oos.writeObject(conversations);
        } catch (Exception e) {
            System.err.println("Error saving conversations: " + e.getMessage());
        }
    }

    /**
     * Save analytics counts to text file (overwrites with current snapshot).
     * Format:
     * [INTENTS]
     * intent:count
     *
     * [SENTIMENTS]
     * sentiment:count
     */
    public static void saveAnalyticsData(Map<String, Integer> intentCounts,
                                         Map<String, Integer> sentimentCounts) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ANALYTICS_FILE, false))) {
            pw.println("[INTENTS]");
            if (intentCounts != null) {
                for (Map.Entry<String, Integer> entry : intentCounts.entrySet()) {
                    pw.println(entry.getKey() + ":" + entry.getValue());
                }
            }
            pw.println();
            pw.println("[SENTIMENTS]");
            if (sentimentCounts != null) {
                for (Map.Entry<String, Integer> entry : sentimentCounts.entrySet()) {
                    pw.println(entry.getKey() + ":" + entry.getValue());
                }
            }
        } catch (IOException e) {
            System.err.println("Error writing analytics: " + e.getMessage());
        }
    }

    /**
     * Load analytics data. Returns an array of two maps: [intentMap, sentimentMap].
     * If file missing or unreadable, returns null.
     */
    public static Map<String, Integer>[] loadAnalyticsData() {
        File f = new File(ANALYTICS_FILE);
        if (!f.exists()) return null;

        Map<String, Integer> intents = new HashMap<>();
        Map<String, Integer> sentiments = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            Map<String, Integer> current = null;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.equalsIgnoreCase("[INTENTS]")) {
                    current = intents;
                    continue;
                }
                if (line.equalsIgnoreCase("[SENTIMENTS]")) {
                    current = sentiments;
                    continue;
                }
                if (current != null && line.contains(":")) {
                    String[] parts = line.split(":", 2);
                    try {
                        current.put(parts[0], Integer.parseInt(parts[1]));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            @SuppressWarnings("unchecked")
            Map<String, Integer>[] out = new Map[]{intents, sentiments};
            return out;
        } catch (IOException e) {
            System.err.println("Error reading analytics file: " + e.getMessage());
            return null;
        }
    }
}
