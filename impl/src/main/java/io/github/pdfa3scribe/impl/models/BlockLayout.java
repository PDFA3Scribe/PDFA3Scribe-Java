package io.github.pdfa3scribe.impl.models;

import java.util.HashMap;
import java.util.Map;

import io.github.pdfa3scribe.api.enums.BlockAlignment.BlockAlignmentX;
import io.github.pdfa3scribe.api.enums.BlockAlignment.BlockAlignmentY;

import lombok.Data;

@Data
public class BlockLayout
{
    private float x;
    private float y;
    private float width;
    private float height;
    private BlockAlignmentX alignX;
    private BlockAlignmentY alignY;

    private static final Map<String, Float> BASE_PADDING = Map.of(
        "top", 0f,
        "bottom", 0f,
        "left", 0f,
        "right", 0f
    );

    private Map<String, Float> padding = new HashMap<>(BASE_PADDING);
}