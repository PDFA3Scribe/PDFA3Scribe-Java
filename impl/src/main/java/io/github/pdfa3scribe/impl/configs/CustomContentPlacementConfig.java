package io.github.pdfa3scribe.impl.configs;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lombok.extern.slf4j.Slf4j;

import io.github.pdfa3scribe.api.enums.CustomContentType;

@Slf4j
public class CustomContentPlacementConfig extends PlacementConfig
{
    private static final String CUSTOM_CONTENT_PLACEMENT_CONFIG_ROOT = "CustomContentPlacement";

    public CustomContentPlacementConfig(byte[] yamlConfigBytes, Map<String, String> dataMap) throws Exception {
        super(yamlConfigBytes, CUSTOM_CONTENT_PLACEMENT_CONFIG_ROOT, dataMap);
    }

    public Optional<String> getContent(Integer index) {
        return getValue(constructPath(index, ".content"), String.class);
    }

    public Optional<CustomContentType> getContentType(Integer index) {
        return getValue(constructPath(index, ".type"), String.class)
                .map(CustomContentType::fromString);
    }

    public String getComputedComplexText(Integer index, Map<String, String> data) {
        return getValue(constructPath(index, ".content"), String.class)
                .map(template -> replacePlaceholders(template, data))
                .orElse(null);
    }

    private String replacePlaceholders(String text, Map<String, String> data) {
        Matcher matcher = Pattern.compile("\\{\\{(.*?)\\}\\}").matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = data.getOrDefault(key, matcher.group(0));
            matcher.appendReplacement(result, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    public int getCustomContentCount() {

        return getConfig().getValue(CUSTOM_CONTENT_PLACEMENT_CONFIG_ROOT, List.class)
                .map(List::size)
                .orElse(0);
    }
}
