package io.github.pdfa3scribe.api;

public interface ContentPlotterFactory {
    ContentPlotter createInstance(ContentWriter contentWriterIntance);
}
