package io.github.pdfa3scribe.api;

import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;

public interface ContentWriterFactory {
    ContentWriter createInstance(PDDocument document, PDPage page) throws IOException;
}
