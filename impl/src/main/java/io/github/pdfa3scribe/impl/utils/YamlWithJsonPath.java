package io.github.pdfa3scribe.impl.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.yaml.snakeyaml.Yaml;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Utility for reading YAML files with JSONPath support.
 */
@Slf4j
public class YamlWithJsonPath {

    private final Map<String, Object> yamlMap;
    private final ObjectMapper objectMapper;

    public YamlWithJsonPath(byte[] yamlBytes) throws Exception {
        this.yamlMap = loadYaml(yamlBytes);
        this.objectMapper = new ObjectMapper();
    }

    private Map<String, Object> loadYaml(byte[] yamlBytes) throws Exception {
        Yaml yaml = new Yaml();
        try {
            InputStream inputStream = new ByteArrayInputStream(yamlBytes);
            Map<String, Object> loaded = yaml.load(inputStream);
            return Objects.requireNonNull(loaded, "YAML load failed: empty or malformed file");
        } catch (Exception e) {
            log.error("Failed to load YAML from input stream: {}", e.getMessage());
            throw new Exception("Error loading YAML file: " + e.getMessage(), e);
        }
    }

    /**
     * Read a value at the given JSONPath and cast it to the given class.
     */
    public <T> Optional<T> getValue(String path, Class<T> clazz) {
        try {
            Object value = JsonPath.read(yamlMap, path);
            if (value == null) return Optional.empty();

            if (value instanceof Double && clazz == Float.class) {
                return Optional.of(clazz.cast(((Double) value).floatValue()));
            }

            return Optional.of(clazz.cast(value));
        } catch (PathNotFoundException e) {
            log.debug("Path not found: {}", path);
        } catch (Exception e) {
            log.warn("Failed to read value at path {}: {}", path, e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Read a value at the given JSONPath and convert it to a complex generic type.
     */
    public <T> Optional<T> getValue(String path, TypeReference<T> typeReference) {
        try {
            Object value = JsonPath.read(yamlMap, path);
            if (value == null) return Optional.empty();

            return Optional.of(objectMapper.convertValue(value, typeReference));
        } catch (PathNotFoundException e) {
            log.debug("Path not found: {}", path);
        } catch (Exception e) {
            log.warn("Failed to convert value at path {}: {}", path, e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Check if a value exists at the given JSONPath.
     */
    public boolean containsValueOf(String path) {
        try {
            JsonPath.read(yamlMap, path);
            return true;
        } catch (PathNotFoundException e) {
            return false;
        } catch (Exception e) {
            log.warn("Error checking path {}: {}", path, e.getMessage());
            return false;
        }
    }

    /**
     * Pretty-print the entire YAML.
     */
    @Override
    public String toString() {
        try {
            return new ObjectMapper(new YAMLFactory()).writeValueAsString(yamlMap);
        } catch (Exception e) {
            return "Error converting YAML to string";
        }
    }

    /**
     * Pretty-print from a specific JSONPath.
     */
    public String toStringFrom(String path) {
        try {
            Object value = JsonPath.read(yamlMap, path);
            return new ObjectMapper(new YAMLFactory()).writeValueAsString(value);
        } catch (Exception e) {
            log.warn("Error converting subpath {} to string: {}", path, e.getMessage());
            return null;
        }
    }
}
