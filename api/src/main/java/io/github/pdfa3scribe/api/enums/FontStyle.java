package io.github.pdfa3scribe.api.enums;

public enum FontStyle
{
    REGULAR, BOLD;

    public static FontStyle fromString(String style)
    {
        if (style == null)
        {
            return REGULAR;
        }
        switch (style.toUpperCase())
        {
            case "BOLD":
                return BOLD;
            case "REGULAR":
            default:
                return REGULAR;
        }
    }
}
