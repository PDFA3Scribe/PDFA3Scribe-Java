package io.github.pdfa3scribe.api;

import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;

import io.github.pdfa3scribe.api.enums.FontStyle;

public interface ContentWriter extends AutoCloseable {

    // === Control text state ===
    void beginText();
    void endText();
    void resetOffset();

    // === Font & text control ===
    void setFontRegular(PDFont font) throws IOException;
    void setFontBold(PDFont font) throws IOException;
    void useFont(FontStyle fontStyle) throws IOException;
    void setFontSize(float fontSize) throws IOException;

    PDFont getCurrentFont();
    float getFontSize();

    // === Drawing methods ===
    void writeBarcode(String text, float x, float y, float width, float height) throws Exception;
    void writeQRCode(String text, float x, float y, float width, float height) throws Exception;

    void writeThaiTextAtNewLine(float offsetX, float offsetY, String text) throws IOException;
    void writeThaiTextAtNewLine(float offsetX, float offsetY, String text, float rotationAngleDeg) throws IOException;

    void drawDashedHorizontalLine(float startX, float endX, float y) throws IOException;
    void setNonStrokingColor(int r, int g, int b) throws IOException;

    // === Calculation helpers ===
    float calStringWidth(String text) throws IOException;
    float calStringCapsHeight() throws IOException;

    // === Utility ===
    PDDocument getDocument();
    PDPage getPage();
    PDPageContentStream getPageContentStream();

    @Override
    void close() throws IOException;
}
