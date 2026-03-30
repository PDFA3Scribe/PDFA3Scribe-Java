package io.github.pdfa3scribe.impl;

import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;

import io.github.pdfa3scribe.api.ContentWriterFactory;

public class ContentWriterFactoryImpl implements ContentWriterFactory
{
    @Override
    public ContentWriterImpl createInstance(PDDocument document, PDPage page) throws IOException
    {
        return new ContentWriterImpl(document, page);
    }
}
