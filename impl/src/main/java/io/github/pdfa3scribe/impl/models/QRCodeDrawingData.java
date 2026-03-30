package io.github.pdfa3scribe.impl.models;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class QRCodeDrawingData {
    private float x;
    private float y;
    private float width;
    private float height;
}