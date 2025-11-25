import java.util.Stack;

/**
 * Robust infix evaluator supporting:
 * - + - * / ^ % (mod)
 * - parentheses
 * - unary minus (e.g., -5, 3 * -2)
 * - right-associative exponent ^ operator
 *
 * This is intentionally simple and safe for common expressions.
 */
public class MathUtility {

    public static double evaluate(String expression) {
        if (expression == null) throw new IllegalArgumentException("Expression is null");
        // Keep allowed characters: digits, operators, parentheses, decimal, and whitespace
        String cleaned = expression.replaceAll("[^0-9+\\-*/().%^\\s]", "");
        if (cleaned.trim().isEmpty()) throw new IllegalArgumentException("Invalid math expression");
        return evaluateExpression(cleaned);
    }

    private static double evaluateExpression(String expr) {
        String postfix = infixToPostfix(expr);
        return evaluatePostfix(postfix);
    }

    // Convert infix to postfix (handles unary minus and ^ right-associative)
    private static String infixToPostfix(String expression) {
        StringBuilder output = new StringBuilder();
        Stack<Character> stack = new Stack<>();

        String s = expression.trim();
        int n = s.length();
        for (int i = 0; i < n; ) {
            char c = s.charAt(i);

            // skip spaces
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            // number (integer or decimal)
            if (Character.isDigit(c) || c == '.') {
                while (i < n && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) {
                    output.append(s.charAt(i));
                    i++;
                }
                output.append(' ');
                continue;
            }

            // handle unary minus: if '-' and (start or after '(' or operator), treat as unary (use 'u' marker)
            if (c == '-') {
                boolean isUnary = (i == 0) || (previousIsOperatorOrLeftParen(s, i - 1));
                if (isUnary) {
                    // push a unary marker: we'll treat it as 'u' with high precedence and right-assoc
                    // encode as '~' in operator stack and as 'u' in output processing (we'll convert during evaluatePostfix)
                    stack.push('~'); // unary minus marker
                    i++;
                    continue;
                }
            }

            if (c == '(') {
                stack.push(c);
                i++;
                continue;
            }

            if (c == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    output.append(stack.pop()).append(' ');
                }
                if (!stack.isEmpty() && stack.peek() == '(') stack.pop();
                i++;
                continue;
            }

            // operator
            if (isOperator(c)) {
                while (!stack.isEmpty() && stack.peek() != '(' && (
                        (isRightAssociative(c) && precedence(c) < precedence(stack.peek())) ||
                                (!isRightAssociative(c) && precedence(c) <= precedence(stack.peek()))
                )) {
                    output.append(stack.pop()).append(' ');
                }
                stack.push(c);
                i++;
                continue;
            }

            // unknown char: skip
            i++;
        }

        while (!stack.isEmpty()) {
            char op = stack.pop();
            output.append(op).append(' ');
        }

        return output.toString().trim();
    }

    private static boolean previousIsOperatorOrLeftParen(String s, int idx) {
        // find previous non-space char
        while (idx >= 0 && Character.isWhitespace(s.charAt(idx))) idx--;
        if (idx < 0) return true;
        char prev = s.charAt(idx);
        return prev == '(' || isOperator(prev) || prev == '~';
    }

    private static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '^' || c == '%';
    }

    private static int precedence(char c) {
        switch (c) {
            case '+':
            case '-':
                return 1;
            case '*':
            case '/':
            case '%':
                return 2;
            case '^':
                return 4;
            case '~': // unary minus marker
                return 5;
            default:
                return -1;
        }
    }

    private static boolean isRightAssociative(char c) {
        return c == '^' || c == '~'; // unary and exponent are right associative
    }

    private static double evaluatePostfix(String postfix) {
        Stack<Double> stack = new Stack<>();
        String[] tokens = postfix.split("\\s+");

        for (String token : tokens) {
            if (token.isEmpty()) continue;
            // unary marker might appear as "~" in postfix if present
            if (token.equals("~")) {
                if (stack.isEmpty()) throw new IllegalArgumentException("Invalid unary usage");
                double a = stack.pop();
                stack.push(-a);
            } else if (isNumber(token)) {
                stack.push(Double.parseDouble(token));
            } else if (token.length() == 1 && isOperator(token.charAt(0))) {
                char op = token.charAt(0);
                if (stack.size() < 2) throw new IllegalArgumentException("Invalid expression");
                double b = stack.pop();
                double a = stack.pop();
                switch (op) {
                    case '+':
                        stack.push(a + b);
                        break;
                    case '-':
                        stack.push(a - b);
                        break;
                    case '*':
                        stack.push(a * b);
                        break;
                    case '/':
                        if (b == 0) throw new ArithmeticException("Division by zero");
                        stack.push(a / b);
                        break;
                    case '^':
                        stack.push(Math.pow(a, b));
                        break;
                    case '%':
                        stack.push(a % b);
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown operator: " + op);
                }
            } else {
                // Might be an operator merged without spaces (rare), handle char-by-char
                char ch = token.charAt(0);
                if (isOperator(ch) && token.length() == 1) {
                    // handled above
                } else {
                    throw new IllegalArgumentException("Unknown token: " + token);
                }
            }
        }

        if (stack.size() != 1) throw new IllegalArgumentException("Invalid expression");
        return stack.pop();
    }

    private static boolean isNumber(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public static String formatResult(double result) {
        if (Double.isInfinite(result) || Double.isNaN(result)) return String.valueOf(result);
        if (result == Math.floor(result)) return String.format("%.0f", result);
        return String.format("%.6g", result);
    }
}
