package io.github.pdfa3scribe.api;

import java.io.File;

/**
 * Interface for plotting structured content onto a PDF.
 */
public interface ContentPlotter {

    /**
     * Plots data using a JSON string and a path to the layout properties file.
     *
     * @param jsonString JSON-formatted string containing the data to plot.
     * @param propertiesFilePath Path to the layout/configuration file.
     * @throws Exception If an error occurs during plotting.
     */
    void plotData(String jsonString, String propertiesFilePath) throws Exception;

    /**
     * Plots data using a JSON string and a layout properties file.
     *
     * @param jsonString JSON-formatted string containing the data to plot.
     * @param propertiesFile File object of the layout/configuration.
     * @throws Exception If an error occurs during plotting.
     */
    void plotData(String jsonString, File propertiesFile) throws Exception;

    /**
     * Plots data using a JSON string and a layout configuration stream.
     *
     * @param jsonString JSON-formatted string containing the data to plot.
     * @param propertiesFileInputStream InputStream of the layout/configuration file.
     * @throws Exception If an error occurs during plotting.
     */
    void plotData(String jsonString, byte[] propertiesFileBytes) throws Exception;
}
