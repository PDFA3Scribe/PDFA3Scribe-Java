package io.github.pdfa3scribe.impl.utils;

public class StringUtils
{
    public static String pad(String input, int expectedLength, String direction, char fillWith) {
        if (input == null) input = "";
        int paddingLength = expectedLength - input.length();
        if (paddingLength <= 0) return input;
    
        StringBuilder padding = new StringBuilder();
        for (int i = 0; i < paddingLength; i++) {
            padding.append(fillWith);
        }
    
        return "left".equalsIgnoreCase(direction)
            ? padding + input
            : input + padding;
    }
}    