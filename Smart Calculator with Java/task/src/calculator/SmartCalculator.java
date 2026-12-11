package calculator;

import java.lang.reflect.Array;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SmartCalculator {
    HashMap<String, BigInteger> variablesStore;

    public SmartCalculator() {
        variablesStore = new HashMap<>();
    }

    public static BigInteger add(BigInteger x, BigInteger y) {
        return x.add(y);
    }

    public static BigInteger subtract(BigInteger x, BigInteger y) {
        return x.subtract(y);
    }

    public static BigInteger multiply(BigInteger x, BigInteger y) {
        return x.multiply(y);
    }

    public static BigInteger divide(BigInteger x, BigInteger y) {
        return x.divide(y);
    }

    public static BigInteger performOperation(BigInteger x, BigInteger y, String operation) {
        return switch (operation) {
            case "+" -> add(x, y);
            case "-" -> subtract(y, x);
            case "*" -> multiply(x, y);
            case "/" -> divide(y, x);
            default -> throw new IllegalStateException("Unexpected value: " + operation);
        };
    }

    public static String getInputType(String input) {
        if (input.startsWith("/")) {
            return "COMMAND";
        }

        if (input.contains("="))
            return "ASSIGNMENT";

        if (input.contains("+") || input.contains("-") || input.contains("*") || input.contains("/"))
            return "EXPRESSION";

        return "ASSIGNMENT";
    }

    public String processCommand(String command) {
        return switch (command) {
            case "/help" -> {
                System.out.println("The program calculates the sum of numbers");
                yield "CONTINUE";
            }
            case "/exit" -> {
                System.out.println("Bye!");
                yield "BREAK";
            }
            default -> {
                System.out.println("Unknown command");
                yield "CONTINUE";
            }
        };
    }

    public void processAssignment(String assignment) {
        String[] parts = assignment.split("\\s*=\\s*");

        if (!validateAssignment(parts))
            return;

        if (parts.length == 1) {
            System.out.println(variablesStore.get(parts[0]));
            return;
        }

        if (parts[1].matches("[a-zA-Z]+")) {
            variablesStore.put(parts[0], variablesStore.get(parts[1]));
            return;
        }

        variablesStore.put(parts[0], new BigInteger(parts[1]));
    }

    public boolean validateAssignment(String[] parts) {
        if (parts.length == 3) {
            System.out.println("Invalid assignment");
            return false;
        }

        if (checkVarNameValid(parts[0])) {
            System.out.println("Invalid identifier");
            return false;
        }

        if (parts.length == 2 && parts[1].matches("-?\\d+"))
            return true;

        if (parts.length == 2 && checkVarNameValid(parts[1])) {
            System.out.println("Invalid assignment");
            return false;
        }

        if (parts.length == 1 && checkVarExists(parts[0]) ||
                parts.length == 2 && checkVarExists(parts[1])) {
            System.out.println("Unknown variable");
            return false;
        }

        return true;
    }

    public static boolean checkVarNameValid(String part) {
        return (!part.matches("\\d+") && part.matches("[^a-zA-Z]+")) ||
                part.matches("[a-zA-Z]+\\d+") ||
                part.matches("[a-zA-Z]+\\d+[a-zA-Z]+") ||
                part.matches("\\d+[a-zA-Z]+");
    }

    public boolean checkVarExists(String var) {
        return var.matches("[a-zA-Z]+") &&
                !variablesStore.containsKey(var);
    }

    public BigInteger calculate(ArrayList<String> parts) {
        if (parts.size() == 1)
            return new BigInteger(parts.getFirst());

        Deque<BigInteger> stack = new ArrayDeque<>();

        while (!parts.isEmpty()) {
            String part = parts.removeFirst();
            if (part.matches("\\d+")) {
                stack.push(new BigInteger(part));
                continue;
            }

            if (part.matches("[a-zA-Z]+") && variablesStore.containsKey(part)) {
                stack.push(variablesStore.get(part));
                continue;
            }

            if (getPrecedence(part) > 0) {
                BigInteger x = stack.pop();
                BigInteger y = stack.pop();
                stack.push(performOperation(x, y, part));
            }
        }

        return stack.pop();
    }

    public void processExpression(String expression) {
        if (validateExpression(expression)) {
            System.out.println("Invalid expression");
            return;
        }

        ArrayList<String> parts = processExpressionInput(expression);

        ArrayList<String> postFixParts = infixToPostFix(parts);

        BigInteger result = calculate(postFixParts);

        System.out.println(result);
    }

    public static boolean validateExpression(String input) {
        return input.matches("\\d+\\+") ||
                input.matches("\\d+-") ||
                input.matches("\\d+\\s+\\d+") ||
                input.matches(".*\\*{2,}.*") ||
                input.matches(".*/{2,}.*") ||
                input.matches(".*\\([^)]+") ||
                input.matches("[^(]+\\)");
    }

    public static Stream<String> processParenthesisSymbols(String symbol) {
        if (symbol.contains("(") || symbol.contains(")")) {
            ArrayList<String> finalParts = new ArrayList<>();
            ArrayList<String> parts =
                    Arrays.stream(symbol.split("")).collect(Collectors.toCollection(ArrayList::new));
            if (symbol.contains("(")) {
                int i = 0;
                while (parts.getFirst().equals("(")) {
                    finalParts.add(parts.removeFirst());
                    i++;
                }
                finalParts.add(symbol.substring(i));
            }

            if (symbol.contains(")")) {
                int i = symbol.length();
                while (parts.getLast().equals(")")) {
                    finalParts.add(parts.removeLast());
                    i--;
                }
                finalParts.addFirst(symbol.substring(0, i));
            }

            return Arrays.stream(finalParts.toArray(new String[0]));
        }
        return Stream.of(symbol);
    }

    public static ArrayList<String> processExpressionInput(String input) {
        return Arrays.stream(input.split(" "))
                .map(symbol -> symbol.replaceAll("\\++", "+"))
                .map(symbol -> symbol.matches("-+") ? symbol.length() % 2 == 0 ? "+" : "-" : symbol)
                .flatMap(SmartCalculator::processParenthesisSymbols)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public static ArrayList<String> infixToPostFix(ArrayList<String> inFixExprParts) {
        ArrayList<String> postFixExpr = new ArrayList<>();

        Deque<String> stack = new ArrayDeque<>();

        while (!inFixExprParts.isEmpty()) {
            String part = inFixExprParts.removeFirst();

            if (part.matches("\\d+") || part.matches("[a-zA-Z]+")) {
                postFixExpr.add(part);
                continue;
            }

            if (part.equals(")")) {
                while (!stack.isEmpty() && !stack.peek().equals("(")) {
                    postFixExpr.add(stack.pop());
                }
                stack.pop();
                continue;
            }

            if (part.equals("(")) {
                stack.push(part);
                continue;
            }

            if (stack.isEmpty() || stack.peek().equals("(") || getPrecedence(part) > getPrecedence(stack.peek())) {
                stack.push(part);
                continue;
            }

            if (getPrecedence(part) <= getPrecedence(stack.peek())) {
                while (!stack.isEmpty() &&
                        (getPrecedence(part) <= getPrecedence(stack.peek()) ||
                                !stack.peek().equals("("))) {
                    postFixExpr.add(stack.pop());
                }
                stack.push(part);
            }
        }

        while (!stack.isEmpty()) {
            postFixExpr.add(stack.pop());
        }

        return postFixExpr;
    }

    public static int getPrecedence(String operator) {
        return switch (operator) {
            case ")" -> 3;
            case "*" -> 2;
            case "/" -> 2;
            case "+" -> 1;
            case "-" -> 1;
            default -> 0;
        };
    }
}
