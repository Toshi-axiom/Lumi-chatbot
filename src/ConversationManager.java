import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Manages conversation history in memory and via DataStorage.
 */
public class ConversationManager {

    private final List<Conversation> conversationHistory;

    public ConversationManager() {
        List<Conversation> loaded = DataStorage.loadConversations();
        if (loaded != null) {
            this.conversationHistory = loaded;
        } else {
            this.conversationHistory = new ArrayList<>();
        }
    }

    public synchronized void addMessage(String sender, String content) {
        if (content == null) return;
        Conversation convo = new Conversation(sender, content, new Date());
        conversationHistory.add(convo);
        DataStorage.saveConversations(conversationHistory);
    }

    public synchronized List<Conversation> getAllConversations() {
        return Collections.unmodifiableList(new ArrayList<>(conversationHistory));
    }

    public synchronized void clearConversations() {
        conversationHistory.clear();
        DataStorage.saveConversations(conversationHistory);
    }
}
