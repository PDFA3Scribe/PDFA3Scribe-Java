package io.github.pdfa3scribe.impl;

import io.github.pdfa3scribe.api.ContentPlotter;
import io.github.pdfa3scribe.api.ContentPlotterFactory;
import io.github.pdfa3scribe.api.ContentWriter;

public class ContentPlotterFactoryImpl implements ContentPlotterFactory
{
    @Override
    public ContentPlotter createInstance(ContentWriter contentWriterInstance)
    {
        return new ContentPlotterImpl((ContentWriterImpl) contentWriterInstance);
    }
}
