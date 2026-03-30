package io.github.pdfa3scribe.api;

import org.apache.pdfbox.pdmodel.PDDocument;

public interface A3ComplianceUtil {
    void applyA3Compliance(PDDocument doc, A3Options options) throws Exception;
}