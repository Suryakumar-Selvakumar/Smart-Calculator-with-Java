package calculator;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        SmartCalculator smCalc = new SmartCalculator();

        label:
        while (true) {
            String input = scanner.nextLine().trim().replaceAll("\\s+", " ");

            if (input.isEmpty())
                continue;

            String inputType = SmartCalculator.getInputType(input);

            switch (inputType) {
                case "COMMAND":
                    String loopOperation = smCalc.processCommand(input);
                    if (!loopOperation.equals("CONTINUE"))
                        break label;
                    break;
                case "ASSIGNMENT":
                    smCalc.processAssignment(input);
                    break;
                case "EXPRESSION":
                    smCalc.processExpression(input);
                    break;
            }
        }
    }
}
