package io.github.pdfa3scribe.impl.models;

import io.github.pdfa3scribe.api.enums.TextPaddingDirection;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TextPadding {
    
    private Integer length;
    private TextPaddingDirection direction;
    private char fillWith;

}
