package io.github.pdfa3scribe.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

import io.github.pdfa3scribe.api.ContentPlotter;
import io.github.pdfa3scribe.api.enums.CustomContentType;
import io.github.pdfa3scribe.api.enums.FontStyle;
import io.github.pdfa3scribe.api.enums.BlockAlignment.BlockAlignmentX;
import io.github.pdfa3scribe.api.enums.BlockAlignment.BlockAlignmentY;
import io.github.pdfa3scribe.impl.configs.ContentPlacementConfig;
import io.github.pdfa3scribe.impl.configs.CustomContentPlacementConfig;
import io.github.pdfa3scribe.impl.configs.PlacementConfig;
import io.github.pdfa3scribe.impl.configs.VariableConfig;
import io.github.pdfa3scribe.impl.models.BarcodeDrawingData;
import io.github.pdfa3scribe.impl.models.BlockLayout;
import io.github.pdfa3scribe.impl.models.Offset;
import io.github.pdfa3scribe.impl.models.QRCodeDrawingData;
import io.github.pdfa3scribe.impl.utils.DateFormatter;
import io.github.pdfa3scribe.impl.utils.FlatJsonUtils;
import io.github.pdfa3scribe.impl.utils.StringUtils;

@Slf4j
public class ContentPlotterImpl implements ContentPlotter
{

    private ContentWriterImpl contentWriter;

    /**
     * Constructor for PDContentPlotter.
     *
     * @param contentWriter The PDContentWriter instance to write content to the PDF.
     */
    public ContentPlotterImpl(ContentWriterImpl contentWriter) {
        this.contentWriter = contentWriter;
    }

    /**
     * Plots data on the PDF content writer based on the provided JSON string and properties file.
     *
     * @param jsonString The JSON string containing the data to plot.
     * @param propertiesFilePath The path to the properties file containing layout and content configurations.
     * @throws Exception If an error occurs during plotting.
     */
    public void plotData(String jsonString, String propertiesFilePath) throws Exception
    {
        try (InputStream propertiesFileInputStream = new FileInputStream(propertiesFilePath)) {
            plotData(jsonString, propertiesFileInputStream.readAllBytes());
        } catch (Exception e) {
            log.error("Error reading properties file: {}", e.getMessage(), e);
            throw new Exception("Error reading properties file: " + e.getMessage(), e);
        }
    }

    /**
     * Plots data on the PDF content writer based on the provided JSON string and properties file.
     *
     * @param jsonString The JSON string containing the data to plot.
     * @param propertiesFile The properties file containing layout and content configurations.
     * @throws Exception If an error occurs during plotting.
     */
    public void plotData(String jsonString, File propertiesFile) throws Exception
    {
        try (InputStream propertiesFileInputStream = new FileInputStream(propertiesFile)) {
            plotData(jsonString, propertiesFileInputStream.readAllBytes());
        } catch (Exception e) {
            log.error("Error reading properties file: {}", e.getMessage(), e);
            throw new Exception("Error reading properties file: " + e.getMessage(), e);
        }
    }

    /**
     * Plots data on the PDF content writer based on the provided JSON string and properties file.
     *
     * @param jsonString The JSON string containing the data to plot.
     * @param propertiesFileInputStream InputStream of the properties file containing layout and content configurations.
     * @throws Exception If an error occurs during plotting.
     */
    public void plotData(String jsonString, byte[] propertiesFileBytes) throws Exception
    {
        float currentFontSize = this.contentWriter.getFontSize();
        Map<String, String> dataMap = FlatJsonUtils.flatRootNode(jsonString);

        ContentPlacementConfig contentPlacementConfig;
        CustomContentPlacementConfig customContentPlacementConfig;
            
        VariableConfig variableConfig = new VariableConfig(propertiesFileBytes);
        variableConfig.appendVariableToDataMap(dataMap);
        
        // LayoutConfigs layout = new LayoutConfigs(propertiesFilePath);
        contentPlacementConfig = new ContentPlacementConfig(propertiesFileBytes, dataMap);
        // Champ Create
        // layout.updateRowCountFromCustomDataList();

        customContentPlacementConfig = new CustomContentPlacementConfig(propertiesFileBytes, dataMap);
        
        // ** Plotting data from layout configs **//
        if (contentPlacementConfig.hasConfigs())
        {
            for (Map.Entry<String, String> entry : dataMap.entrySet())
            {
                String fieldName = entry.getKey();
                String fieldValue = entry.getValue();
                
                readConfigAndPlot(contentPlacementConfig, fieldName, fieldValue, currentFontSize);
            }
        }
        
        // ** Plotting data from custom content configs **//
        if (customContentPlacementConfig.hasConfigs())
        {
            int customContentCount = customContentPlacementConfig.getCustomContentCount();
            for (int i = 0; i < customContentCount; i++)
            {
                final int index = i;
                String content;

                CustomContentType customContentType = customContentPlacementConfig.getContentType(index)
                    .orElseThrow(() -> new IllegalArgumentException("Content type not found for index: " + index));
                if (customContentType == CustomContentType.COMPLEX_TEXT)
                {
                    content = customContentPlacementConfig.getComputedComplexText(index, dataMap);
                }
                else
                {
                    content = customContentPlacementConfig.getContent(index)
                    .orElseThrow(() -> new IllegalArgumentException("Content not found for index: " + index));
                }

                readConfigAndPlot(customContentPlacementConfig, index, content, currentFontSize);
            }
        }
    }

    private <I> void readConfigAndPlot(PlacementConfig config, I identifier, String content, float currentFontSize) throws Exception
    {
        if (content == null || content.isEmpty())
        {
            log.warn("Content is null or empty for identifier: {}", identifier);
            return;
        }

        if (config.isConfigFounded(identifier))
        {
            log.info("Config found for identifier: {}", identifier);
        }
        else
        {
            log.warn("Config not found for identifier: {}", identifier);
            return;
        }

        String formattedContent = content;

        QRCodeDrawingData qrCodeDrawingData = config.getQRCodeDrawingData(identifier);
        if (qrCodeDrawingData != null)
        {
            contentWriter.writeQRCode(content, qrCodeDrawingData.getX(), qrCodeDrawingData.getY(), qrCodeDrawingData.getWidth(), qrCodeDrawingData.getHeight());
            return;
        }

        BarcodeDrawingData barcodeDrawingData = config.getBarcodeDrawingData(identifier);
        if (barcodeDrawingData != null)
        {
            contentWriter.writeBarcode(content, barcodeDrawingData.getX(), barcodeDrawingData.getY(), barcodeDrawingData.getWidth(), barcodeDrawingData.getHeight());
            return;
        }

        // 1. format float
        String step1 = config.getFloatingPoint(identifier)
            .map(fp -> {
                if (fp > 0) {
                    try {
                        return String.format("%." + fp + "f", Float.parseFloat(content));
                    } catch (NumberFormatException e) {
                        log.warn("Unable to parse float for identifier {} with value {}", identifier, content);
                        return content;
                    }
                } else {
                    return content.split("\\.")[0];
                }
            })
            .orElse(content);

        // 2. add % if required
        String step2 = config.getShowAsPercentage(identifier)
            .map(ignored -> step1 + "%")
            .orElse(step1);

        // 3. format date
        String step3 = config.getDateFormat(identifier)
            .map(format -> DateFormatter.formatDateTime(step2, format))
            .orElse(step2);

        // 4. apply padding
        String step4 = config.getTextPadding(identifier)
            .map(pad -> StringUtils.pad(step3, pad.getLength(), pad.getDirection().name(), pad.getFillWith()))
            .orElse(step3);

        formattedContent = step4;
        
        FontStyle fontStyle = config.getFontStyle(identifier)
                                .orElse(FontStyle.REGULAR);
        
        Float fontSize = config.getFontSize(identifier)
                            .orElse(null);

        float x;
        float y;
        
        if (config.isBlockLayout(identifier))
        {
            BlockLayout blockLayout = config.getBlockLayout(identifier)
                                        .orElseThrow(() -> new IllegalArgumentException("Block layout not found for identifier: " + identifier));
            Offset offset = calculateBlockOffset(blockLayout, formattedContent);
            x = offset.getX();
            y = offset.getY();
        }
        else
        {
            x = config.getX(identifier)
                    .orElseThrow(() -> new IllegalArgumentException("X position not found for identifier: " + identifier));
            y = config.getY(identifier)
                    .orElseThrow(() -> new IllegalArgumentException("Y position not found for identifier: " + identifier));
        }

        float textRotation = config.getTextRotation(identifier);
    
        writeText(formattedContent, x, y, textRotation, fontStyle, fontSize, currentFontSize);
    }

    /**
     * Calculates the offset for a block layout based on its alignment and padding.
     *
     * @param blockLayout The BlockLayout object containing layout properties.
     * @param content The content to be placed within the block.
     * @return An Offset object representing the calculated position.
     * @throws Exception If an error occurs during calculation.
     */
    private Offset calculateBlockOffset(BlockLayout blockLayout, String content) throws Exception
    {
        float x = blockLayout.getX();
        float y = blockLayout.getY();
        float width = blockLayout.getWidth();
        float height = blockLayout.getHeight();
        
        
        BlockAlignmentX alignX = blockLayout.getAlignX();
        BlockAlignmentY alignY = blockLayout.getAlignY();
        
        float textWidth = contentWriter.calStringWidth(content);
        float textCapsHeight = contentWriter.calStringCapsHeight();
        
        if (alignX == BlockAlignmentX.LEFT)
        {
            x = x + blockLayout.getPadding().get("left");
        }
        else if (alignX == BlockAlignmentX.RIGHT)
        {
            x = x + width - textWidth - blockLayout.getPadding().get("right");
        }
        else if (alignX == BlockAlignmentX.CENTER)
        {
            x = x + (width - textWidth) / 2;
        }
        
        
        if (alignY == BlockAlignmentY.TOP)
        {
            y = y + height - textCapsHeight - blockLayout.getPadding().get("top");
        }
        else if (alignY == BlockAlignmentY.BOTTOM)
        {
            y = y + blockLayout.getPadding().get("bottom");
        }
        else if (alignY == BlockAlignmentY.CENTER)
        {
            y = y + (height - textCapsHeight) / 2;
        }

        return new Offset(x, y);
    }

    /**
     * Writes text to the PDF content writer at the specified position with the given rotation and style.
     *
     * @param content The text content to write.
     * @param x The x-coordinate for the text position.
     * @param y The y-coordinate for the text position.
     * @param textRotation The rotation angle for the text in degrees.
     * @param fontStyle The font style to use for the text.
     * @param fontSize The font size to use for the text, or null to use the default size.
     * @param originalFontSize The original font size before any changes.
     * @throws Exception If an error occurs during writing.
     */
    private void writeText(String content, float x, float y, float textRotation, FontStyle fontStyle, Float fontSize, float originalFontSize) throws Exception
    {
        this.contentWriter.useFont(fontStyle);
        if (fontSize != null) {
            this.contentWriter.setFontSize(fontSize);
        }
        this.contentWriter.beginText();
        this.contentWriter.writeThaiTextAtNewLine(x, y, content, textRotation);
        this.contentWriter.endText();
        this.contentWriter.setFontSize(originalFontSize);
    }
}

