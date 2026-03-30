package io.github.pdfa3scribe.impl.models;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class BarcodeDrawingData {
    private float x;
    private float y;
    private float width;
    private float height;
}