import java.io.Serializable;
import java.util.Date;

/**
 * Simple serializable conversation entry.
 */
public class Conversation implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String sender;
    private final String message;
    private final Date timestamp;

    public Conversation(String sender, String message, Date timestamp) {
        this.sender = sender == null ? "unknown" : sender;
        this.message = message == null ? "" : message;
        this.timestamp = timestamp == null ? new Date() : timestamp;
    }

    public String getSender() {
        return sender;
    }

    public String getMessage() {
        return message;
    }

    public Date getTimestamp() {
        return new Date(timestamp.getTime());
    }

    @Override
    public String toString() {
        return sender + " (" + timestamp + "): " + message;
    }
}
