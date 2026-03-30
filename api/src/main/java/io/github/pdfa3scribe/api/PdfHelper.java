package io.github.pdfa3scribe.api;

import java.io.IOException;
import java.util.ServiceLoader;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;

public class PdfHelper {
    private static volatile ContentPlotterFactory plotterFactoryInstance;
    private static volatile ContentWriterFactory writerFactoryInstance;
    private static volatile A3ComplianceUtilFactory pdfA3HelperFactoryInstance;

    // Private constructor to prevent direct instantiation
    private PdfHelper() {}

    // --- Helper for PDContentPlotterFactory ---
    private static ContentPlotterFactory getPlotterFactory() {
        if (plotterFactoryInstance == null) {
            synchronized (PdfHelper.class) { // Thread-safe singleton
                if (plotterFactoryInstance == null) {
                    ServiceLoader<ContentPlotterFactory> loader = ServiceLoader.load(ContentPlotterFactory.class);
                    plotterFactoryInstance = loader.findFirst()
                            .orElseThrow(() -> new IllegalStateException("No ContentPlotterFactory implementation found. Ensure 'pdfa3scribe-impl' is on the classpath."));
                }
            }
        }
        return plotterFactoryInstance;
    }

    /**
     * Creates a new instance of PDContentPlotter using the found factory.
     * @param contentWriterInstance The PDContentWriter instance to associate with the plotter.
     * @return A new PDContentPlotter instance.
     */
    public static ContentPlotter createPlotter(ContentWriter contentWriterInstance) {
        return getPlotterFactory().createInstance(contentWriterInstance);
    }

    // --- Helper for PDContentWriterFactory ---
    private static ContentWriterFactory getWriterFactory() {
        if (writerFactoryInstance == null) {
            synchronized (PdfHelper.class) { // Thread-safe singleton
                if (writerFactoryInstance == null) {
                    ServiceLoader<ContentWriterFactory> loader = ServiceLoader.load(ContentWriterFactory.class);
                    writerFactoryInstance = loader.findFirst()
                            .orElseThrow(() -> new IllegalStateException("No ContentWriterFactory implementation found. Ensure 'pdfa3scribe-impl' is on the classpath."));
                }
            }
        }
        return writerFactoryInstance;
    }

    /**
     * Creates a new instance of PDContentWriter using the found factory.
     * @param document The PDDocument to write to.
     * @param page The PDPage to write to.
     * @return A new PDContentWriter instance.
     * @throws IOException If there's an I/O error during writer creation.
     */
    public static ContentWriter createWriter(PDDocument document, PDPage page) throws IOException {
        return getWriterFactory().createInstance(document, page);
    }

    // --- Helper for A3ComplianceUtilFactory ---
    private static A3ComplianceUtilFactory getA3ComplianceUtilFactory() {
        if (pdfA3HelperFactoryInstance == null) {
            synchronized (PdfHelper.class) { // Thread-safe singleton
                if (pdfA3HelperFactoryInstance == null) {
                    ServiceLoader<A3ComplianceUtilFactory> loader = ServiceLoader.load(A3ComplianceUtilFactory.class);
                    pdfA3HelperFactoryInstance = loader.findFirst()
                            .orElseThrow(() -> new IllegalStateException("No A3ComplianceUtilFactory implementation found. Ensure 'pdfa3scribe-impl' is on the classpath."));
                }
            }
        }
        return pdfA3HelperFactoryInstance;
    }

    /**
     * Creates a new instance of A3ComplianceUtil using the found factory.
     * @param document The PDDocument to work with.
     * @param page The PDPage to work with.
     * @return A new PdfA3Helper instance.
     * @throws IOException If there's an I/O error during helper creation.
     */
    public static A3ComplianceUtil createA3ComplianceUtil() throws IOException {
        return getA3ComplianceUtilFactory().createInstance();
    }
}