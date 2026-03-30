package io.github.pdfa3scribe.api;

import lombok.Data;

@Data
public class A3Options {

    /**
     * Optons for configuring PDF/A-3 compliance.
     * This includes metadata embedding, color profiles, and document information.
     * <p>
     * The options are used to ensure that the PDF document meets the PDF/A-3 standard,
     * which is an ISO-standardized version of PDF specifically designed for long-term preservation of electronic documents.
     * <p>
     * The options include:
     * <ul>
     * <li>Embedded file bytes: The raw bytes of the embedded file (e.g., XML) required if {@code includeXmlMetadata} is {@code true}.</li>
     * <li>Embedded file name: The name of the embedded file (e.g., "invoice.xml") required if {@code includeXmlMetadata} is {@code true}.</li>
     * <li>Embedded file type: The MIME type of the embedded file (e.g., "application/xml") required if {@code includeXmlMetadata} is {@code true}.</li>
     * <li>Include XML metadata: A boolean flag indicating whether to include XMP metadata and attach the embedded file.</li>
     * <li>XMP template path: The file path to the XMP template (UTF-8 encoded) required if {@code includeXmlMetadata} is {@code true}.</li>
     * <li>Color profile path: The file path to the ICC color profile, such as "sRGB IEC61966-2.1.icc", required.</li>
     * <li>Document type: The document file name (e.g., "Tax Receipt.pdf") required.</li>
     * <li>Document version: The document version (e.g., "2.0") required.</li>
     * <li>Color profile: The color profile object containing ICC profile data, which can be used to set the color profile for the PDF document.</li>
     * </ul>
     * <p>
     * This class provides a way to configure these options and validate them before use.
     * It ensures that all required fields are provided and valid, throwing an {@link IllegalArgumentException} if any required field is missing.
     */
    public A3Options() {
        // Default constructor
    }

    /**
     * Raw bytes of the embedded file (e.g., XML).
     * Required if {@code includeXmlMetadata} is {@code true}.
     */
    private byte[] embeddedFileBytes;

    /**
     * The name of the embedded file (e.g., "invoice.xml").
     * Required if {@code includeXmlMetadata} is {@code true}.
     */
    private String embeddedFileName;

    /**
     * MIME type of the embedded file (e.g., "application/xml").
     * Required if {@code includeXmlMetadata} is {@code true}.
     */
    private String embeddedFileType;

    /**
     * Whether to include XMP metadata and attach the embedded file.
     */
    private boolean includeXmlMetadata;

    /**
     * File path to the XMP template (UTF-8 encoded).
     * Required if {@code includeXmlMetadata} is {@code true}.
     */
    private String xmpTemplatePath;

    /**
     * The document file name (e.g., "Tax Receipt.pdf").
     * Required.
     */
    private String documentType;

    /**
     * The document version (e.g., "2.0").
     * Required.
     */
    private String documentVersion;

    /**
     * The color profile object containing ICC profile data.
     * This can be used to set the color profile for the PDF document.
     */
    private ColorProfile colorProfile;
    
    /**
     * Validate this configuration for required fields based on the state.
     * @throws IllegalArgumentException if any required field is missing.
     */
    public void validate() {
        if (includeXmlMetadata) {
            if (embeddedFileBytes == null || embeddedFileBytes.length == 0) {
                throw new IllegalArgumentException("embeddedFileBytes must not be null or empty when includeXmlMetadata is true.");
            }
            if (embeddedFileName == null || embeddedFileName.isBlank()) {
                throw new IllegalArgumentException("embeddedFileName is required when includeXmlMetadata is true.");
            }
            if (embeddedFileType == null || embeddedFileType.isBlank()) {
                throw new IllegalArgumentException("embeddedFileType is required when includeXmlMetadata is true.");
            }
            if (xmpTemplatePath == null || xmpTemplatePath.isBlank()) {
                throw new IllegalArgumentException("xmpTemplatePath is required when includeXmlMetadata is true.");
            }
        }
        if (documentType == null || documentType.isBlank()) {
            throw new IllegalArgumentException("documentType is required.");
        }
        if (documentVersion == null || documentVersion.isBlank()) {
            throw new IllegalArgumentException("documentVersion is required.");
        }
        if (colorProfile == null) {
            throw new IllegalArgumentException("colorProfile must not be null.");
        }
    }
}
