package io.github.pdfa3scribe.impl.configs;

import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;

public interface PDFConfig {

    <T> Optional<T> getValue(String path, Class<T> type);

    <T> Optional<T> getValue(String path, TypeReference<T> type);

    boolean contains(String path);
}