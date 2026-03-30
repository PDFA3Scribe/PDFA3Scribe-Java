package io.github.pdfa3scribe.impl;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.Map;

import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.cos.COSArray;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentCatalog;
import org.apache.pdfbox.pdmodel.PDDocumentNameDictionary;
import org.apache.pdfbox.pdmodel.PDEmbeddedFilesNameTreeNode;
import org.apache.pdfbox.pdmodel.common.filespecification.PDComplexFileSpecification;
import org.apache.pdfbox.pdmodel.common.filespecification.PDEmbeddedFile;

public class AttachmentHelper {
   
    /**
     * แนบไฟล์จากอาร์เรย์ของไบต์เข้ากับเอกสาร PDF
     *
     * @param doc เอกสาร PDF ที่จะแนบไฟล์
     * @param embedFileBytes อาร์เรย์ของไบต์ที่เป็นเนื้อหาของไฟล์
     * @param fileName ชื่อไฟล์ที่จะแสดงในเอกสาร PDF
     * @param subType MIME type ของไฟล์ (เช่น "application/pdf", "image/png")
     * @throws IOException หากเกิดข้อผิดพลาดในการประมวลผล
     * @throws IllegalArgumentException หาก fileName หรือ subType เป็นค่าว่าง
     */
    public static void attachFile(PDDocument doc, byte[] embedFileBytes, String fileName, String subType) throws IOException {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be null or empty when attaching from bytes.");
        }
        
        // พยายามอนุมาน subType หากไม่ได้ระบุมา หรือใช้ค่า default
        if (subType == null || subType.trim().isEmpty()) {
            String fileExtension = FilenameUtils.getExtension(fileName);
            if (fileExtension != null && !fileExtension.isEmpty()) {
                try {
                    // ใช้ dummy path เพื่อ probe contentType
                    subType = Files.probeContentType(FileSystems.getDefault().getPath("temp." + fileExtension));
                } catch (IOException e) {
                    // ไม่ต้องทำอะไรถ้า probe ล้มเหลว ปล่อยให้ใช้ค่า default ต่อไป
                }
            }
            if (subType == null || subType.trim().isEmpty()) {
                subType = "application/octet-stream"; // Default generic binary type
            }
        }

        PDComplexFileSpecification fs = new PDComplexFileSpecification();
        fs.setFile(fileName);
        COSDictionary dict = fs.getCOSObject();
        dict.setName("AFRelationship", "Alternative");
        dict.setString("UF", fileName);

        try (InputStream is = new ByteArrayInputStream(embedFileBytes)) {
            PDEmbeddedFile ef = new PDEmbeddedFile(doc, is);
            ef.setModDate(new GregorianCalendar());
            ef.setSize(embedFileBytes.length);
            ef.setCreationDate(new GregorianCalendar());
            ef.setSubtype(subType);
            fs.setEmbeddedFile(ef);
        }

        // จัดการกับ PDEmbeddedFilesNameTreeNode และ PDDocumentNameDictionary ให้กระชับขึ้น
        PDDocumentCatalog catalog = doc.getDocumentCatalog();
        PDDocumentNameDictionary names = catalog.getNames();
        if (names == null) {
            names = new PDDocumentNameDictionary(catalog);
            catalog.setNames(names);
        }

        PDEmbeddedFilesNameTreeNode efTree = names.getEmbeddedFiles();
        if (efTree == null) {
            efTree = new PDEmbeddedFilesNameTreeNode();
            names.setEmbeddedFiles(efTree);
        }

        // หากต้องการเพิ่มหลายไฟล์ ควรใช้ map.put() แทน Collections.singletonMap()
        // ในกรณีนี้จะแทนที่ชื่อเดิมหากซ้ำ
        Map<String, PDComplexFileSpecification> embeddedFilesMap = efTree.getNames();
        if (embeddedFilesMap == null) {
            embeddedFilesMap = Collections.singletonMap(fileName, fs);
        } else {
            embeddedFilesMap.put(fileName, fs); // เพิ่มไฟล์ใหม่
        }
        efTree.setNames(embeddedFilesMap); // เซ็ต map กลับคืน

        // เพิ่มไฟล์ไปยัง "AF" (Associated Files) array ใน catalog's dictionary
        COSDictionary catalogDict = catalog.getCOSObject();
        COSArray afArray = (COSArray) catalogDict.getItem("AF");
        if (afArray == null) {
            afArray = new COSArray();
            catalogDict.setItem("AF", afArray);
        }
        afArray.add(fs.getCOSObject());
    }
}
