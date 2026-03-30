package io.github.pdfa3scribe.impl.configs;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;

import io.github.pdfa3scribe.api.enums.CustomDataType;
import io.github.pdfa3scribe.api.enums.MustacheType;
import io.github.pdfa3scribe.impl.utils.ArrayUtils;
import io.github.pdfa3scribe.impl.utils.DateFormatter;
import io.github.pdfa3scribe.impl.utils.MustacheUtils;
import io.github.pdfa3scribe.impl.utils.YamlWithJsonPath;

@Slf4j
public class VariableConfig implements PDFConfig {

    private YamlWithJsonPath config;
    // private Map<String, String> customDataMap = new HashMap<>();
    private final String VARIABLE_CONFIG_ROOT = "Variable";

    public VariableConfig(byte[] yamlConfigBytes) throws Exception
    {
        try
        {
            this.config = new YamlWithJsonPath(yamlConfigBytes);
        }
        catch (Exception e)
        {
            throw new Exception("Error loading properties file: " + e.getMessage(), e);
        }
    }

    public void appendVariableToDataMap(Map<String, String> dataMap)
    {
        int customDataCount = this.getCustomDataCount();
        log.info("Custom data count: " + customDataCount);
        for (int i = 0; i < customDataCount; i++)
        {
            final int index = i;
            if (contains(indexPath(i, "")))
            {
                // CustomDataType contentType = CustomDataType.fromString(this.getValue(path + ".type", String.class).toUpperCase());
                log.info("Custom data index: " + getValue(indexPath(i, ".type"), String.class));
                CustomDataType contentType = getValue(indexPath(i, ".type"), String.class)
                                                .map(CustomDataType::fromString)
                                                .orElseThrow(() -> new IllegalArgumentException("Invalid content type for index: " + index));
                if (contentType != null)
                {
                    String keyName = null;
                    String content = null;
                    if (contentType == CustomDataType.RAW_DATA)
                    {
                        // evaluateRawData(i);
                        String[] rawData = evaluateRawData(i);
                        keyName = rawData[0];
                        content = rawData[1];
                    }
                    else if (contentType == CustomDataType.COMPLEX_DATA)
                    {
                        // evaluateComplexData(i, dataMap);
                        String[] complexData = evaluateComplexData(i, dataMap);
                        keyName = complexData[0];
                        content = complexData[1];
                    }
                    else
                    {
                        throw new IllegalArgumentException("Unsupported content type: " + contentType);
                    }

                    if (keyName == null || content == null)
                    {
                        throw new IllegalArgumentException("Key name or content is null for index: " + index);
                    }
                    dataMap.put(keyName, content);
                }
            }
        }
    }

    private String[] evaluateRawData(int index)
    {
        String keyName = getValue(indexPath(index, ".name"), String.class)
                .orElseThrow(() -> new IllegalArgumentException("Key name not found for index: " + index));
        String content = getValue(indexPath(index, ".content"), String.class)
                .orElseThrow(() -> new IllegalArgumentException("Content not found for index: " + index));

        log.info("Raw data evaluated: " + keyName + " = " + content);
        return new String[]{keyName, content};
    }

    private String[] evaluateComplexData(int index, Map<String, String> dataMap)
    {
        String keyName = getValue(indexPath(index, ".name"), String.class)
                .orElseThrow(() -> new IllegalArgumentException("Key name not found for index: " + index));
        String content = getValue(indexPath(index, ".content"), String.class)
                .orElseThrow(() -> new IllegalArgumentException("Content not found for index: " + index));

        Map<String, String> operations = getValue(indexPath(index, ".operations"), new TypeReference<Map<String, String>>() {})
                .orElse(null);

        // for (Map.Entry<String, String> entry : dataMap.entrySet())
        // {
        //     content = content.replace("{{" + entry.getKey() + "}}", entry.getValue().toString());
        // }

        // Champ =============================================================================
        MustacheType checkMustacheType = MustacheUtils.checkMustacheTypes(content);
        if (checkMustacheType.equals(MustacheType.ARRAY_LENGTH)) 
        {
            String dataMapKey = MustacheUtils.extractKeyFromMustache(content);
            int count = ArrayUtils.countItemsInArray(dataMapKey, dataMap);
            content = String.valueOf(count);
        } 
        else if (checkMustacheType.equals(MustacheType.VARIABLE)) 
        {   
            if (MustacheUtils.countMustacheExpressions(content) > 1) 
            {
                content = MustacheUtils.resolveMustacheString(content, dataMap);
            } 
            else 
            {
                String dataMapKey = MustacheUtils.extractKeyFromMustache(content);
                content = dataMap.getOrDefault(dataMapKey, "");
            }

        } 
        else if (checkMustacheType.equals(MustacheType.CALCULATE))
        {    
            String resultByCalculateString = MustacheUtils.computeExpressionFromMustache(content, dataMap);
            content = resultByCalculateString;
        }
        else  
        {
            for (Map.Entry<String, String> entry : dataMap.entrySet()) 
            {
                content = entry.getValue();
            }
        }
        // Champ =============================================================================

        if (operations != null)
        {
            for (Map.Entry<String, String> entry : operations.entrySet())
            {
                String operationType = entry.getKey();
                String operationValue = entry.getValue();

                if ("dateFormat".equalsIgnoreCase(operationType))
                {
                    content = DateFormatter.formatDateTime(content, operationValue);
                }
            }
        }

        log.info("Complex data evaluated: " + keyName + " = " + content);
        return new String[]{keyName, content};
    }
    private String indexPath(Integer index, String pathSuffix) {
        return VARIABLE_CONFIG_ROOT + "[" + index + "]" + pathSuffix;
    }

    @Override
    public <T> Optional<T> getValue(String path, Class<T> clazz) {
        return config.getValue(path, clazz);
    }

    @Override
    public <T> Optional<T> getValue(String path, TypeReference<T> type) {
        return config.getValue(path, type);
    }

    @Override
    public boolean contains(String path) {
        return config.containsValueOf(path);
    }

    @Override
    public String toString() {
        return VARIABLE_CONFIG_ROOT + ": " + this.config.toStringFrom(VARIABLE_CONFIG_ROOT);
    }

    private int getCustomDataCount() {
        return config.getValue(VARIABLE_CONFIG_ROOT, List.class)
                .map(List::size)
                .orElse(0);
    }

    // public Map<String, String> getDataMap() {
    //     return this.customDataMap;
    // }

    public boolean hasConfigs() {
        return this.config != null;
    }
}
