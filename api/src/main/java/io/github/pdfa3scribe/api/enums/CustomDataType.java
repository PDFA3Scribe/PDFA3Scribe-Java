package io.github.pdfa3scribe.api.enums;

public enum CustomDataType {
    RAW_DATA("rawData"),
    COMPLEX_DATA("complexData");

    private final String type;

    CustomDataType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public static CustomDataType fromString(String type) {
        for (CustomDataType customDataType : CustomDataType.values()) {
            if (customDataType.type.equalsIgnoreCase(type)) {
                return customDataType;
            }
        }
        throw new IllegalArgumentException("No enum constant for type: " + type);
    }
}
