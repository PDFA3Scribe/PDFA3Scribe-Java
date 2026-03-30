package io.github.pdfa3scribe.impl.utils;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class ExpressionEvaluator {

    public static String evaluateExpression(String expression) {
        try {
            Expression ex = new ExpressionBuilder(expression).build();
            double result = ex.evaluate();
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new IllegalArgumentException("Invalid expression: " + expression);
            }
            return String.valueOf(result);
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
