package io.github.pdfa3scribe.impl.utils;

import java.util.Optional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ConvertValueUtils {

    private ConvertValueUtils() {
        
    }

    public static <T> Optional<T> convert(String val, Class<T> clazz, String path) {
        try {
            if (clazz == Float.class) {
                return Optional.of(clazz.cast(Float.parseFloat(val)));
            } else if (clazz == Integer.class) {
                return Optional.of(clazz.cast(Integer.parseInt(val)));
            } else if (clazz == String.class) {
                return Optional.of(clazz.cast(val));
            }
        } catch (Exception e) {
            log.warn("Cannot convert value '{}' to {} at path {}: {}", val, clazz.getSimpleName(), path, e.getMessage());
        }
        return Optional.empty();
    }
}
