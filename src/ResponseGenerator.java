import java.util.Map;
import java.util.Random;

/**
 * Simple response generator with personality.
 */
public class ResponseGenerator {

    private static final Random rnd = new Random();

    public static String generate(String intent, Map<String, String> entities) {
        if (intent == null) intent = "unknown";

        switch (intent) {

            case "greeting":
                return pick(
                        "Hey there! How can I help you today?",
                        "Hello! I'm Lumi 🌙 What can I do for you?",
                        "Hi! I'm here and ready to help!"
                );

            case "goodbye":
                return pick(
                        "Goodbye! Take care 💙",
                        "See you later! Come back anytime.",
                        "Bye! It was great chatting with you."
                );

            case "casual_greeting":
                return pick(
                        "I'm doing great! Thanks for asking 😊 How about you?",
                        "Feeling good and ready to help! What about you?",
                        "All systems running perfectly 😄 How are *you*?"
                );

            case "help":
                return pick(
                        "Sure! Tell me what you need help with.",
                        "I'm here to help — just say what you need!",
                        "Happy to assist you. What's up?"
                );

            case "question":
                return pick(
                        "That's an interesting question. What exactly would you like to know?",
                        "Good question! Tell me more about what you're asking.",
                        "Let me think… can you give me more context?"
                );

            case "information":
                return "Sure — what would you like me to explain?";

            case "command":
                return "I can try to do that. Tell me more!";

            case "math":
                return "math_expression";

            default:
                if (entities != null && !entities.isEmpty()) {
                    return "I see you mentioned: " + entities.toString() + ". How can I help with that?";
                }

                return pick(
                        "I'm not sure I understood that. Could you rephrase?",
                        "Hmm, I'm still learning — say that differently?",
                        "Tell me a bit more so I can help!"
                );
        }
    }

    private static String pick(String... options) {
        return options[rnd.nextInt(options.length)];
    }
}
