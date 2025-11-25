/**
 * VoiceInputHandler stub for Option A (no external JSAPI dependencies).
 * This file intentionally does NOT use javax.speech.*.
 */
public class VoiceInputHandler {

    public static void initialize() {
        System.out.println("VoiceInputHandler.initialize() called — speech disabled in this build.");
    }

    public static void startListening() {
        System.out.println("VoiceInputHandler.startListening() called — speech disabled.");
    }

    public static void stopListening() {
        System.out.println("VoiceInputHandler.stopListening() called — speech disabled.");
    }

    public static void simulateRecognizedText(String text) {
        ChatbotProcessor processor = new ChatbotProcessor();
        String response = processor.processMessage(text);
        System.out.println("User: " + text);
        System.out.println("Lumi: " + response);
    }
}
