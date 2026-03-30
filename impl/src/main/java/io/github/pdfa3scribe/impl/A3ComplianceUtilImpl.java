package io.github.pdfa3scribe.impl;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentCatalog;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.common.PDMetadata;
import org.apache.pdfbox.pdmodel.graphics.color.PDOutputIntent;
import org.apache.xmpbox.XMPMetadata;
import org.apache.xmpbox.schema.DublinCoreSchema;
import org.apache.xmpbox.schema.PDFAIdentificationSchema;
import org.apache.xmpbox.xml.XmpSerializer;

import io.github.pdfa3scribe.api.A3Options;
import io.github.pdfa3scribe.api.ColorProfile;
import io.github.pdfa3scribe.api.A3ComplianceUtil;

public class A3ComplianceUtilImpl implements A3ComplianceUtil
{
    
    @Override
    public void applyA3Compliance(PDDocument document, A3Options options) throws Exception {

        if (options == null) {
            throw new IllegalArgumentException("A3Options cannot be null");
        } else {
            options.validate();
        }

        if (options.isIncludeXmlMetadata()) {
            setXMPMetadata(document);
            AttachmentHelper.attachFile(document, options.getEmbeddedFileBytes(), options.getEmbeddedFileName(), options.getEmbeddedFileType());
        }

        PDDocumentCatalog cat = generateA3CompliantCatalog(
            document, options.getXmpTemplatePath(),
            options.getEmbeddedFileName(), options.getDocumentType(), options.getDocumentVersion());

        addOutputIntent(document, cat, options.getColorProfile());
    }
    
    // // TODO: ออกแบบ overload ใหม่
    // public static void addA3Embedded(PDDocument document, String embeddedFilePath, String xmlFlag, String xmlTemplatePath, String colorProfilePath) throws Exception
    // {
    //     try
    //     {
    //         if(xmlFlag != null && xmlFlag.equals("Y"))
    //         {
    //             setXMPMetadata(document);
    //             AttachmentHelper.attachFile(document, embeddedFilePath);
    //         }
            
    //         String embeddedFileName = new File(embeddedFilePath).getName();
    //         PDDocumentCatalog cat = generateA3CompliantCatalog(document, xmlTemplatePath, embeddedFileName, "Tax Receipt", "2.0");
            
    //         // Add OutputIntent
    //         File colorPFile = new File(colorProfilePath);
    //         InputStream colorProfile = new FileInputStream(colorPFile);

    //         if (colorProfile.available() == 0)
    //         {
    //             throw new IOException("Color profile file not found: " + colorPFile.getAbsolutePath());
    //         }
    //         addOutputIntent(document, cat, colorProfile);         
    //     }
    //     catch (IOException e)
    //     {
    //         e.printStackTrace();
    //     }

    // }

    // public static void addA3Embedded(PDDocument document, byte[] embeddedFileBytes, String embeddedFileName, String embeddedFileType, String xmlFlag, String xmlTemplatePath, String colorProfilePath) throws Exception
    // {
    //     try
    //     {
    //         if(xmlFlag != null && xmlFlag.equals("Y"))
    //         {
    //             setXMPMetadata(document);
    //             AttachmentHelper.attachFile(document, embeddedFileBytes, embeddedFileName, embeddedFileType);
    //         }
            
    //         PDDocumentCatalog cat = generateA3CompliantCatalog(document, xmlTemplatePath, embeddedFileName, "Tax Receipt", "2.0");
            
    //         // Add OutputIntent
    //         File colorPFile = new File(colorProfilePath);
    //         InputStream colorProfile = new FileInputStream(colorPFile);

    //         if (colorProfile.available() == 0)
    //         {
    //             throw new IOException("Color profile file not found: " + colorPFile.getAbsolutePath());
    //         }
    //         addOutputIntent(document, cat, colorProfile);         
    //     }
    //     catch (IOException e)
    //     {
    //         e.printStackTrace();
    //     }
    // }
    
    private static void setXMPMetadata(PDDocument document) throws Exception
    {
        // Add XMP metadata
        XMPMetadata xmpMetadata = XMPMetadata.createXMPMetadata();

        DublinCoreSchema dc = xmpMetadata.createAndAddDublinCoreSchema();
        dc.setFormat("application/pdf");

        PDFAIdentificationSchema pdfaid = xmpMetadata.createAndAddPDFAIdentificationSchema();
        pdfaid.setPart(3);
        pdfaid.setConformance("U");
        
        // Serialize XMP metadata to byte array
        ByteArrayOutputStream xmpOutputStream = new ByteArrayOutputStream();
        XmpSerializer xmpSerializer = new XmpSerializer();
        xmpSerializer.serialize(xmpMetadata, xmpOutputStream, true);

        PDMetadata metadata = new PDMetadata(document);
        metadata.importXMPMetadata(xmpOutputStream.toByteArray());
        document.getDocumentCatalog().setMetadata(metadata);
    }

    private static void addOutputIntent(PDDocument doc, PDDocumentCatalog cat, ColorProfile colorProfile) throws IOException
    {
        if (cat.getOutputIntents().isEmpty())
        {

            if (colorProfile == null) {
                throw new IllegalArgumentException("ColorProfile cannot be null when adding OutputIntent.");
            } else {
                colorProfile.validate();
            }

            InputStream colorProfileInputStream = colorProfile.getColorProfileInputStream();
            if (colorProfileInputStream.available() == 0) {
                throw new IOException("Color profile input stream is empty or not available.");
            }
            PDOutputIntent oi = new PDOutputIntent(doc, colorProfileInputStream);
            oi.setInfo(colorProfile.getInfo());
            oi.setOutputCondition(colorProfile.getOutputCondition());
            oi.setOutputConditionIdentifier(colorProfile.getOutputConditionIdentifier());
            oi.setRegistryName(colorProfile.getRegistryName());
            cat.addOutputIntent(oi);
        }

    }

    private static PDDocumentCatalog generateA3CompliantCatalog(PDDocument doc, String xmpTemplatePath, String docFileName, String documentType, String docVersion) throws Exception
    {
        PDDocumentCatalog cat = doc.getDocumentCatalog();
        PDDocumentInformation pdd = doc.getDocumentInformation();
        PDMetadata metadata = new PDMetadata(doc);
        cat.setMetadata(metadata);

        PDDocumentInformation pdi = new PDDocumentInformation();
        pdi.setProducer(pdd.getProducer());
        pdi.setAuthor(pdd.getAuthor());
        pdi.setTitle(pdd.getTitle());
        pdi.setSubject(pdd.getSubject());
        pdi.setKeywords(pdd.getKeywords());

        // Set OID
        // pdi.setCustomMetadataValue("OID", "10.2.3.65.5");
        doc.setDocumentInformation(pdi);

        // use for eTax invoice only
        Charset charset = StandardCharsets.UTF_8;

        byte[] fileBytes = Files.readAllBytes(new File(xmpTemplatePath).toPath());
        String content = new String(fileBytes, charset);
        content = content.replaceAll("@DocumentFileName", docFileName);
        content = content.replaceAll("@DocumentType", documentType);
        content = content.replaceAll("@DocumentVersion", docVersion);

        byte[] editedBytes = content.getBytes(charset);

        metadata.importXMPMetadata(editedBytes);

        return cat;
    }
}
