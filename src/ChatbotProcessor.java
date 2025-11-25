import java.util.List;
import java.util.Map;

/**
 * Core processor that takes a user message, identifies intent, extracts entities,
 * checks the KnowledgeBase, and generates a bot response.
 * Ensures analytics is always logged, even for early math or knowledge answers.
 */
public class ChatbotProcessor {

    private final MLModelProcessor nlpModel;
    private final AnalyticsEngine analyticsEngine;

    public ChatbotProcessor() {
        this.nlpModel = new MLModelProcessor();
        this.analyticsEngine = AnalyticsEngine.getInstance();
    }

    public String processMessage(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            // still log an "empty" intent for analytics
            analyticsEngine.processMessage(new Message("[EMPTY]"));
            return "Please say something!";
        }

        // Step 1: Tokenize
        List<String> tokens = MLModelProcessor.tokenize(userMessage);

        // Step 2: Extract entities
        Map<String, String> entities = nlpModel.extractEntities(tokens);

        // Step 3: Predict intent
        String intent = MLModelProcessor.predictIntent(userMessage);

        // --- NEW: KnowledgeBase lookup (for direct factual Qs) ---
        String kbAnswer = KnowledgeBase.lookup(userMessage);
        if (kbAnswer != null) {
            analyticsEngine.processMessage(new Message(userMessage));
            return kbAnswer;
        }
        // -------------------------------------------------------

        String response;

        // Step 4: Handle math expressions (keep intent "math")
        if ("math".equals(intent)) {
            try {
                double result = MathUtility.evaluate(userMessage);
                String formattedResult = MathUtility.formatResult(result);
                response = "The answer is: " + formattedResult;
            } catch (Exception e) {
                response = "I couldn't calculate that. Please check your expression.";
            }
            // Log analytics (must log before returning)
            analyticsEngine.processMessage(new Message(userMessage));
            return response;
        }

        // Step 5: Generate response
        response = ResponseGenerator.generate(intent, entities);

        // If generator indicates math expression placeholder
        if ("math_expression".equals(response)) {
            try {
                double result = MathUtility.evaluate(userMessage);
                String formattedResult = MathUtility.formatResult(result);
                response = "The answer is: " + formattedResult;
            } catch (Exception e) {
                response = "I couldn't calculate that. Please check your expression.";
            }
        }

        // Log analytics
        analyticsEngine.processMessage(new Message(userMessage));

        return response;
    }
}
