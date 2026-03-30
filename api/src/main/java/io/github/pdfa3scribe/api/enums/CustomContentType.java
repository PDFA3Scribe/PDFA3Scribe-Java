package io.github.pdfa3scribe.api.enums;

public enum CustomContentType {
    PLAIN_TEXT("plainText"),
    COMPLEX_TEXT("complexText");

    private final String type;

    CustomContentType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public static CustomContentType fromString(String type) {
        for (CustomContentType contentType : CustomContentType.values()) {
            if (contentType.type.equalsIgnoreCase(type)) {
                return contentType;
            }
        }
        throw new IllegalArgumentException("No enum constant for type: " + type);
    }
}
