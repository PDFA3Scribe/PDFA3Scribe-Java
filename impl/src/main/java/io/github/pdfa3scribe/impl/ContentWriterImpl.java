package io.github.pdfa3scribe.impl;

import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.util.Matrix;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.QRCodeWriter;
import io.github.pdfa3scribe.api.ContentWriter;
import io.github.pdfa3scribe.api.enums.FontStyle;

public class ContentWriterImpl implements ContentWriter
{

    private static final float INITIAL_FONT_SIZE = 12;
    private static final PDFont PLACEHOLDER_FONT = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private PDPageContentStream contentStream;
    private PDFont font;
    private PDFont fontRegular;
    private PDFont fontBold;
    private PDFont currentFont = fontRegular;
    private float fontSize = INITIAL_FONT_SIZE;
    private final PDDocument document;
    private final PDPage page;

    private float currentOffsetX = 0f;
    private float currentOffsetY = 0f;

    public ContentWriterImpl(PDDocument document, PDPage page) throws IOException
    {
        if (document == null) {
            throw new IllegalArgumentException("Document cannot be null");
        }
        if (page == null) {
            throw new IllegalArgumentException("Page cannot be null");
        }
        this.document = document;
        this.page = page;
        this.contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true);
        // this.contentStream.setFont(INITIAL_FONT, INITIAL_FONT_SIZE);
    }

    public void close() throws IOException
    {
        if (this.contentStream != null) {
            this.contentStream.close();
        }
    }

    public void resetOffset()
    {
        this.currentOffsetX = 0f;
        this.currentOffsetY = 0f;
    }

    public void beginText() {
        try {
            this.contentStream.beginText();
            this.resetOffset();
        } catch (IOException e) {
            throw new RuntimeException("Error beginning text stream", e);
        }
    }
    
    public void endText() {
        try {
            this.contentStream.endText();
            this.resetOffset();
        } catch (IOException e) {
            throw new RuntimeException("Error ending text stream", e);
        }
    }

    @Deprecated
    public void writeTextAtNewLine(float offsetX, float offsetY, String text) throws IOException
    {
        this.contentStream.newLineAtOffset(offsetX, offsetY);
        this.contentStream.showText(text);
    }

    public void writeBarcode(String vaBarcodeText, float pnX, float pnY, float pnWidth, float pnHeight) throws Exception
    {
        try
        {
            final int vnWidth = 300; // Width of the barcode
            final int vnHeight = 20; // Height of the barcode

            // Generate the Code 128 barcode
            Code128Writer voBarcodeWriter = new Code128Writer();
            BitMatrix voBitMatrix = voBarcodeWriter.encode(vaBarcodeText, BarcodeFormat.CODE_128, vnWidth, vnHeight);

            // Convert BitMatrix to BufferedImage using MatrixToImageWriter
            BufferedImage voBarcodeImage = MatrixToImageWriter.toBufferedImage(voBitMatrix);

            // Convert BufferedImage to byte array (in PNG format)
            java.io.ByteArrayOutputStream voByteArrayOutputStream = new java.io.ByteArrayOutputStream();
            ImageIO.write(voBarcodeImage, "png", voByteArrayOutputStream);
            byte[] voBarcodeBytes = voByteArrayOutputStream.toByteArray();

            // Create a PDImageXObject from the byte array
            PDImageXObject voPDImage = PDImageXObject.createFromByteArray(this.document, voBarcodeBytes, "Barcode");

            // Insert the image into the PDF document at the desired location
            PDPageContentStream voContentStream = new PDPageContentStream(this.document, this.page, PDPageContentStream.AppendMode.APPEND, true);

            // Set the position and size for the barcode on the PDF page
            //         float x = 230; // X-coordinate (adjust as needed)
            //         float y = 337; // Y-coordinate (adjust as needed)
            //         float barcodeWidth = 300; // Width of the barcode on the PDF page
            //         float barcodeHeight = 22; // Height of the barcode on the PDF page
            float voX = pnX; // X-coordinate (adjust as needed)
            float voY = pnY; // Y-coordinate (adjust as needed)
            float voBarcodeWidth = pnWidth; // Width of the barcode on the PDF page
            float voBarcodeHeight = pnHeight; // Height of the barcode on the PDF page

            // Draw the barcode image
            voContentStream.drawImage(voPDImage, voX, voY, voBarcodeWidth, voBarcodeHeight);

            voContentStream.close();

            //System.out.println("Barcode added to PDF!");
        }
        catch(Exception ex)
        {
            throw new Exception(new StringBuffer("SignPDF.addBarcodeToPDF : ").append(ex.getMessage()).toString());
        }
    }

    // สร้าง qr code และวาดลงใน pdf : qr data, ตำแหน่ง x, ตำแหน่ง y, ความกว้างของรูป, ความสูงของรูป
    public void writeQRCode(String vaQRCodeText, float pnX, float pnY, float vnQRCodeWidth, float vnQRCodeHeight) throws Exception
    {
        try
        {
            final int vnWidth = 300; // Width of the QR code
            final int vnHeight = 300; // Height of the QR code

            // Step 1: Generate QR code in memory as a BufferedImage
            QRCodeWriter voQRCodeWriter = new QRCodeWriter();
            BitMatrix voBitMatrix = voQRCodeWriter.encode(vaQRCodeText, BarcodeFormat.QR_CODE, vnWidth, vnHeight);

            // Convert BitMatrix to BufferedImage 
            BufferedImage voQRImage = MatrixToImageWriter.toBufferedImage(voBitMatrix);

            // Step 2: Convert BufferedImage to byte array (in PNG format)
            java.io.ByteArrayOutputStream voByteArrayOutputStream = new java.io.ByteArrayOutputStream();
            ImageIO.write(voQRImage, "png", voByteArrayOutputStream);
            byte[] voQRCodeBytes = voByteArrayOutputStream.toByteArray();

            // Step 3: Create a PDImageXObject from the byte array
            PDImageXObject voPDImage = PDImageXObject.createFromByteArray(document, voQRCodeBytes, "QRCode");

            // Step 4: Insert the image into the PDF document at the desired location
            PDPageContentStream voContentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true);

            // Draw the QR code image
            voContentStream.drawImage(voPDImage, pnX, pnY, vnQRCodeWidth, vnQRCodeHeight);

            voContentStream.close();

            //System.out.println("QR Code added to PDF!");
        }
        catch(Exception ex)
        {
            throw new Exception(new StringBuffer("SignPDF.addQRCodeToPDF : ").append(ex.getMessage()).toString());
        }
    }

    public void writeThaiTextAtNewLine(float offsetX, float offsetY, String text) throws IOException
    {
        this.writeThaiTextAtNewLine(offsetX, offsetY, text, 0);
    }

    /**
     * Write Thai text at a new line with the specified offset.
     * This method handles Thai diacritics and floating vowels.
     * It calculates the correct position for each character based on its type.
     * @param offsetX
     * @param offsetY
     * @param text
     * @throws IOException
     * 
     * @author Sittha Manittayakul
     * @since 2025-04-23
     */
    public void writeThaiTextAtNewLine(float offsetX, float offsetY, String text, float rotationAngleDeg) throws IOException {
        final float startX = offsetX + this.currentOffsetX;
        final float startY = offsetY + this.currentOffsetY;
    
        // 1. คำนวณความกว้างของข้อความทั้งหมด
        float textWidth = calStringWidth(text);
        float textHeight = calStringCapsHeight();
    
        // 2. หาจุดศูนย์กลางของข้อความ
        float centerX = startX + (textWidth / 2f);
        float centerY = startY + (textHeight / 2f);
    
        // 3. แปลงองศาเป็นเรเดียน
        double angleRad = Math.toRadians(rotationAngleDeg);
    
        // 4. สร้าง matrix สำหรับหมุนรอบ centerX, centerY
        Matrix transform = new Matrix();
        transform.translate(centerX, centerY);
        transform.rotate((float) angleRad);
        transform.translate(-centerX, -centerY);
    
        float cursorX = startX;
        float cursorY = startY;
    
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
    
            // คำนวณ offset วรรณยุกต์ (เหมือนเดิม)
            Point2D.Float offset = getDiacriticOffset(text, i); // แยกเป็นเมธอดช่วยไว้ก็ได้
            float dx = offset.x * (fontSize / 12f);
            float dy = offset.y * (fontSize / 12f);
    
            // ตั้ง font
            if (this.currentFont == null && this.fontRegular != null) {
                this.contentStream.setFont(fontRegular, fontSize);
            } else if (this.currentFont == null && this.fontRegular == null) {
                this.contentStream.setFont(PLACEHOLDER_FONT, fontSize);
            } else {
                this.contentStream.setFont(currentFont, fontSize);
            }
    
            // วางแต่ละตัวอักษร พร้อมรวม matrix หมุน
            Matrix placeAtCursor = Matrix.getTranslateInstance(cursorX + dx, cursorY + dy);
            Matrix finalMatrix = placeAtCursor.multiply(transform);
    
            this.contentStream.setTextMatrix(finalMatrix);
            this.contentStream.showText(String.valueOf(ch));
    
            // เลื่อน cursor ถ้าไม่ใช่วรรณยุกต์
            int type = Character.getType(ch);
            if (type != Character.NON_SPACING_MARK && type != Character.COMBINING_SPACING_MARK) {
                float advance = calStringWidth(String.valueOf(ch));
                cursorX += advance;
            }
        }
    
        // รีเซ็ตตำแหน่ง
        this.contentStream.setTextMatrix(Matrix.getTranslateInstance(startX, startY));
        this.currentOffsetX = startX;
        this.currentOffsetY = startY;
    }

    private Point2D.Float getDiacriticOffset(String text, int index) {
        char ch = text.charAt(index);
    
        // วรรณยุกต์ที่รองรับ
        Map<Character, Point2D.Float> diacriticOffsetsNormal = Map.ofEntries(
            Map.entry('\u0e48', new Point2D.Float(0f, 0f)),
            Map.entry('\u0e49', new Point2D.Float(0f, 0f)),
            Map.entry('\u0e4a', new Point2D.Float(0f, 0f)),
            Map.entry('\u0e4b', new Point2D.Float(0f, 0f)),
            Map.entry('\u0e4c', new Point2D.Float(0f, 0f))
        );
    
        float baseMinus = 2.5f;
        float baseFontSize = 10f;
        float scale = (float) Math.sqrt(fontSize / baseFontSize);
        float minusFactor = baseMinus * scale;
    
        Map<Character, Point2D.Float> diacriticOffsetsLowered = Map.ofEntries(
            Map.entry('\u0e48', new Point2D.Float(0f, -minusFactor)),
            Map.entry('\u0e49', new Point2D.Float(0f, -minusFactor)),
            Map.entry('\u0e4a', new Point2D.Float(0f, -minusFactor)),
            Map.entry('\u0e4b', new Point2D.Float(0f, -minusFactor)),
            Map.entry('\u0e4c', new Point2D.Float(0f, -minusFactor))
        );
    
        Set<Character> floatingVowels = Set.of('\u0e31', '\u0e34', '\u0e35', '\u0e36', '\u0e37');
    
        if (!diacriticOffsetsNormal.containsKey(ch)) return new Point2D.Float(0f, 0f);
    
        char prev = (index > 0) ? text.charAt(index - 1) : '\0';
        char next = (index + 1 < text.length()) ? text.charAt(index + 1) : '\0';
    
        boolean afterFloatingVowel = floatingVowels.contains(prev);
        boolean afterLowerVowel = prev == '\u0e38' || prev == '\u0e39';
        boolean beforeLowerVowel = next == '\u0e38' || next == '\u0e39';
        boolean beforeExceptedVowel = next == '\u0e33';
    
        if (afterFloatingVowel || beforeExceptedVowel) {
            return diacriticOffsetsNormal.get(ch);
        } else if (afterLowerVowel || beforeLowerVowel) {
            return diacriticOffsetsLowered.get(ch);
        } else {
            return diacriticOffsetsLowered.get(ch);
        }
    }
    
    
    @Deprecated
    private void updateFont() throws IOException
    {
        if (this.contentStream != null) {
            this.contentStream.setFont(this.font, this.fontSize);
        }
    }

    private void updateCurrentFont() throws IOException
    {
        if (this.contentStream != null) {
            this.contentStream.setFont(this.currentFont, this.fontSize);
        }
    }

    @Deprecated
    public void setFont(PDFont font) throws IOException
    {
        if (font == null) {
            throw new IllegalArgumentException("Font cannot be null");
        }
        this.font = font;
        updateFont();
    }

    public void setFontRegular(PDFont fontRegular) throws IOException
    {
        this.fontRegular = fontRegular;
    }

    public void setFontBold(PDFont fontBold) throws IOException
    {
        this.fontBold = fontBold;
    }

    public void useFont(FontStyle fontStyle) throws IOException
    {
        if (fontStyle == null) {
            throw new IllegalArgumentException("Font style cannot be null");
        }
        switch (fontStyle) {
            case BOLD:
                this.currentFont = this.fontBold;
                break;
            case REGULAR:
                this.currentFont = this.fontRegular;
                break;
            default:
                throw new IllegalArgumentException("Invalid font style: " + fontStyle);
        }
        updateCurrentFont();
    }

    public void setFontSize(float fontSize) throws IOException
    {
        if (fontSize <= 0) {
            throw new IllegalArgumentException("Font size must be greater than zero");
        }
        this.fontSize = fontSize;
        // updateFont();
        updateCurrentFont();
    }

    public PDPageContentStream getPageContentStream()
    {
        return this.contentStream;
    }

    @Deprecated
    public PDFont getFont()
    {
        return this.font;
    }

    public PDFont getCurrentFont()
    {
        return this.currentFont;
    }

    public float getFontSize()
    {
        return this.fontSize;
    }

    public void drawDashedHorizontalLine(float startX, float endX, float y) throws IOException {
        this.contentStream.setStrokingColor(0, 0, 0);
        this.contentStream.setLineWidth(0.5f);
        this.contentStream.setLineDashPattern(new float[]{0.5f, 1.5f}, 0); // จุดไข่ปลาเล็ก ๆ
        this.contentStream.moveTo(startX, y);
        this.contentStream.lineTo(endX, y);
        this.contentStream.stroke();
        this.contentStream.setLineDashPattern(new float[]{}, 0); // กลับมาเส้นปกติ
    }

    public void setNonStrokingColor(int r, int g, int b) throws IOException {
        this.contentStream.setNonStrokingColor(new java.awt.Color(r, g, b));
    }
    
    public PDDocument getDocument()
    {
        return this.document;
    }

    public PDPage getPage()
    {
        return this.page;
    }

    public float calStringWidth(String text) throws IOException
    {
        return this.currentFont.getStringWidth(text) / 1000 * this.fontSize;
    }

    public float calStringCapsHeight() throws IOException
    {
        return this.currentFont.getFontDescriptor().getCapHeight() / 1000 * this.fontSize;
    }
}
