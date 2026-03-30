package io.github.pdfa3scribe.impl.utils;

import static io.github.pdfa3scribe.impl.utils.ArrayUtils.*;
import static io.github.pdfa3scribe.impl.utils.ExpressionEvaluator.*;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.pdfa3scribe.api.enums.MustacheType;
public class MustacheUtils {

    // get key from Mustache variable and getdata from dataMap
    public static String getvalueFormMustache(String mustache, Map<String, String> dataMap) {
        MustacheType mustacheType = checkMustacheTypes(mustache);
        if (mustacheType.equals(MustacheType.NOT_MUSTACHE)) {
            return mustache; 
        } else{
            return dataMap.getOrDefault(extractKeyFromMustache(mustache), "");
        }
    }

    public static MustacheType checkMustacheTypes(String content) {
        if (content.startsWith("[") && content.endsWith("]")) {
            return MustacheType.CALCULATE;
        }
        if (!content.startsWith("{{") || !content.endsWith("}}")) {
            return MustacheType.NOT_MUSTACHE;
        }
        else {
            String rawKey = content.substring(2, content.length() - 2).trim();
            // ตรวจสอบกรณี array เช่น {{#xxx}}
            if (rawKey.startsWith("#")) {
                String key = rawKey.substring(1).trim();
                // {{#200}}
                if (key.matches("\\d+")) {
                    throw new IllegalArgumentException("Invalid mustache key: " + key + " is pure number");
                }
                return MustacheType.ARRAY_LENGTH;
            }
            // {{200}} หรือ {{int}}
            if (rawKey.matches("\\d+")) {
                throw new IllegalArgumentException("Invalid mustache key: " + rawKey + " is pure number");
            }
            if (rawKey.equals("int")) {
                throw new IllegalArgumentException("Invalid mustache key: 'int' is not allowed");
            }
        }
        return MustacheType.VARIABLE;
    }

     public static String extractKeyFromMustache(String content) {
        if (content == null) return "";

        String trimmed = content.trim();

        if (trimmed.startsWith("{{#") && trimmed.endsWith("}}")) 
        {
            return trimmed.substring(3, trimmed.length() - 2).trim();
        } 
        else if (trimmed.startsWith("{{") && trimmed.endsWith("}}")) 
        {
            return trimmed.substring(2, trimmed.length() - 2).trim();
        }
        else if(trimmed.startsWith("[") && trimmed.endsWith("]"))
        {
            return trimmed.substring(1, trimmed.length() - 1).trim();
        }
  
        return trimmed;
    }

    public static String computeExpressionFromMustache(String content, Map<String, String> dataMap) {
        // System.out.println("evaluateMustacheExpression : " + content);
        String expression = extractKeyFromMustache(content);
        // System.out.println("original expression: " + expression);
        Pattern pattern = Pattern.compile("\\{\\{#?[^{}]+}}");
        Matcher matcher = pattern.matcher(expression);

        StringBuffer replacedExpression = new StringBuffer();

        while (matcher.find()) {
            String mustache = matcher.group(); // เช่น {{x}}, {{#array}}, {{a.b}}, etc.
            // System.out.println("mustache : " + mustache);

            MustacheType mustacheType = checkMustacheTypes(mustache);
            // System.out.println("mustacheType : " + mustacheType.getType());

            String keyAfterExtract = extractKeyFromMustache(mustache);
            String value;

            if (mustacheType.equals(MustacheType.ARRAY_LENGTH)) {
                int count = countItemsInArray(keyAfterExtract, dataMap);
                value = String.valueOf(count);
            } else if (mustacheType.equals(MustacheType.VARIABLE)) {
                // value = dataMap.getOrDefault(key, "0");
                value = getvalueFormMustache(mustache, dataMap);
                if (value == null || value.trim().isEmpty()) 
                {
                    value = "0";
                }
                // System.out.println("dataMapKey : " + keyAfterExtract);
                // System.out.println("value Type Of : " + value.getClass().getName());
                // System.out.println("value : " + value);
            } else {
                value = "0";
            }

            // System.out.println("keyAfterExtract : " + keyAfterExtract);
            // แทนที่ mustache ด้วยค่าใน expression โดย escape เพื่อไม่ให้ break regex
            matcher.appendReplacement(replacedExpression, Matcher.quoteReplacement(value));
        }

        matcher.appendTail(replacedExpression);

        // System.out.println("replacedExpression : " + replacedExpression);

        return evaluateExpression(replacedExpression.toString());
    }

    public static String resolveMustacheString(String content, Map<String, String> dataMap) {
        Pattern pattern = Pattern.compile("\\{\\{([^{}]+)}}");
        Matcher matcher = pattern.matcher(content);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String key = matcher.group(1).trim(); // เอา key ด้านใน {{ }}
            String replacement = dataMap.getOrDefault(key, "");
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(result);
        return result.toString();
    }

    public static int countMustacheExpressions(String content) {
        Pattern pattern = Pattern.compile("\\{\\{([^{}]+)}}");
        Matcher matcher = pattern.matcher(content);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }


}