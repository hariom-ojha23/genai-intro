package self.hariom.genaiintro.aitools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CalculatorTool {

    @Tool(description =
    """
        Performs arithmetic calculations.
        Supported operations: +, -, *, /, %, ^
    """)
    public double calculate(
            @ToolParam(description = "Operation: +, -, *, /, %, ^")
            String operation,
            @ToolParam(description = "First operand")
            double a,
            @ToolParam(description = "Second operand")
            double b
    ) {
        log.info("Calculating  {} {} {}", a, operation, b);

        return switch (operation) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> {
                if (b == 0) {
                    throw new IllegalArgumentException("Cannot divide by zero");
                }

                yield a / b;
            }
            case "%" -> {
                if (b == 0) {
                    throw new IllegalArgumentException("Cannot calculate mod by zero");
                }

                yield a % b;
            }
            case "^" -> Math.pow(a, b);
            default -> throw new IllegalArgumentException("Unknown operation");
        };
    }
}
