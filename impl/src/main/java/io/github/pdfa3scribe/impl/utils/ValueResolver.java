package io.github.pdfa3scribe.impl.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import io.github.pdfa3scribe.api.enums.MustacheType;

import java.util.Map;
import java.util.Optional;

public class ValueResolver {

    private final YamlWithJsonPath config;
    private final Map<String, String> dataMap;

    public ValueResolver(YamlWithJsonPath config, Map<String, String> dataMap) {
        this.config = config;
        this.dataMap = dataMap;
    }

    public <T> Optional<T> resolveDynamicValue(String path, Class<T> clazz) {
        Object value = config.getValue(path, Object.class).orElse(null);
        if (value == null) {
            return Optional.empty();
            
        } else {
            MustacheType checkMustacheType = MustacheUtils.checkMustacheTypes(value.toString());   
            if (checkMustacheType.equals(MustacheType.CALCULATE)) {
                String dataEvaluate = MustacheUtils.computeExpressionFromMustache(value.toString(), dataMap);
                return ConvertValueUtils.convert(dataEvaluate, clazz, path);
            } 
            else if (checkMustacheType.equals(MustacheType.ARRAY_LENGTH)) {
                int count = ArrayUtils.countItemsInArray(value.toString(), dataMap);
                return ConvertValueUtils.convert(String.valueOf(count), clazz, path);
            }
            else if (checkMustacheType.equals(MustacheType.VARIABLE)) {     
                String resolved = MustacheUtils.getvalueFormMustache(value.toString(), dataMap);
                return ConvertValueUtils.convert(resolved, clazz, path);
            } else {
                 return config.getValue(path, clazz);
            } 
        }       
    }

    public <T> Optional<T> resolveDynamicValue(String path, TypeReference<T> type) {
        return config.getValue(path, type);
    }

    public boolean contains(String path) {
        return config.containsValueOf(path);
    }
}
