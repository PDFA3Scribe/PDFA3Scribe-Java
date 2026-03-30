package io.github.pdfa3scribe.api;

import java.io.InputStream;

import lombok.Data;

@Data
public class ColorProfile {

    /**
     * ColorProfile is a class that represents a color profile used in PDF documents.
     * It contains information about the color profile such as its name, output condition,
     * output condition identifier, registry name, and the ICC profile data.
     * This class is typically used to set the color profile for a PDF document to ensure
     * that colors are rendered correctly according to the specified profile.
     * <p>
     * The color profile can be used to ensure that the colors in the PDF document
     * are consistent and accurate across different devices and viewing conditions.
     * It is particularly important for professional printing and graphic design applications
     * where color accuracy is critical.
     * <p>
     * The class provides fields for the color profile's name, output condition,
     * output condition identifier, registry name, and an InputStream for the ICC profile data.
     * These fields can be set to configure the color profile as needed.
     * <p>
     * Example usage:
     * <pre>
     * ColorProfile colorProfile = new ColorProfile();
     * colorProfile.setInfo("sRGB IEC61966-2.1");
     * colorProfile.setOutputCondition("sRGB IEC61966-2.1");
     * colorProfile.setOutputConditionIdentifier("sRGB IEC61966-2.1");
     * colorProfile.setRegistryName("http://www.color.org/sRGB.xmp");
     * InputStream iccProfileStream = new FileInputStream("path/to/sRGB.icc");
     * colorProfile.setColorProfile(iccProfileStream);
     * </pre>
     * This class provides a way to configure these options and validate them before use.
     * It ensures that all required fields are provided and valid, throwing an {@link IllegalArgumentException} if any required field is missing.
     */
    public ColorProfile() {
        // Default constructor
    }

    /**
     * The name of the color profile. 
     */
    private String info;

    /**
     * The output condition of the color profile.
     */
    private String outputCondition;

    /**
     * The identifier for the output condition.
     */
    private String outputConditionIdentifier;

    /**
     * The registry name of the color profile.
     */
    private String registryName;

    /**
     * The ICC profile data as an InputStream.
     * This can be used to set the color profile for the PDF document.
     */
    private InputStream colorProfileInputStream;

    /**
     * Validate this configuration for required fields based on the state.
     * @throws IllegalArgumentException if any required field is missing.
     */
    public void validate() {
        if (info == null || info.isBlank()) {
            throw new IllegalArgumentException("info is required.");
        }
        if (outputCondition == null || outputCondition.isBlank()) {
            throw new IllegalArgumentException("outputCondition is required.");
        }
        if (outputConditionIdentifier == null || outputConditionIdentifier.isBlank()) {
            throw new IllegalArgumentException("outputConditionIdentifier is required.");
        }
        if (registryName == null || registryName.isBlank()) {
            throw new IllegalArgumentException("registryName is required.");
        }
        if (colorProfileInputStream == null) {
            throw new IllegalArgumentException("colorProfile must not be null.");
        }
    }
}
