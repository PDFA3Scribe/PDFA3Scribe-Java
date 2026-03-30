package io.github.pdfa3scribe.api.enums;

public enum MustacheType {
    NOT_MUSTACHE("notMustache"),
    CALCULATE("calculate"),
    ARRAY_LENGTH("arrayLength"),
    VARIABLE("variable");

    private final String type;

    MustacheType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public static MustacheType fromString(String text) {
        for (MustacheType b : MustacheType.values()) {
            if (b.type.equalsIgnoreCase(text)) {
                return b;
            }
        }
        throw new IllegalArgumentException("No constant with text " + text + " found");
    }
}
