/**
 * Launches the Neon Chatbot UI (JavaFX Application).
 * Acts as the program entry point.
 */
public class NeonChatbotApp {

    public static void main(String[] args) {
        System.out.println("Starting Neon Chatbot...");
        VoiceInputHandler.initialize();  // safe stub in this build
        NeonChatbotUI.main(args);
    }
}
