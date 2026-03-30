# PDFA3Scribe

[![Maven Central](https://img.shields.io/maven-central/v/io.github.pdfa3scribe/pdfa3scribe.svg?label=Maven%20Central)](https://search.maven.org/search?q=g:%22io.github.pdfa3scribe%22%20AND%20a:%22pdfa3scribe%22)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

**PDFA3Scribe** is a powerful, enterprise-grade Java library designed to simplify complex PDF generation and manipulation. It provides a high-level abstraction over Apache PDFBox, enabling developers to plot structured data (JSON) onto PDF layouts defined via YAML or Properties files, ensuring PDF/A-3 compliance, and embedding dynamic content like Barcodes, QR Codes, and Mustache-templated text.

## 📖 Background

This project began as a hobby implementation to solve real-world PDF generation challenges during my time as a **Programmer Intern**. What started as a utility to streamline workflows has been rebranded and open-sourced to help the broader Java community handle PDF/A-3 compliance and data-driven PDF plotting with ease.

## 🚀 Key Features

- **📊 Data-Driven Plotting**: Seamlessly map JSON data to PDF layouts using YAML configuration.
- **🛡️ PDF/A-3 Compliance**: Easily generate ISO-standardized PDF/A-3 documents for long-term preservation.
- **🔗 File Embedding**: Attach XML or other data files directly into your PDF (ZUGFeRD/Factur-X style).
- **🏷️ Dynamic Content**:
  - **Barcodes & QR Codes**: Generate and place barcodes (Code 128, etc.) and QR codes with precise positioning.
  - **Mustache Templating**: Use Mustache syntax for dynamic text replacement.
- **🎨 Rich Styling**: Control fonts, colors, alignment, padding, and block layouts.
- **Metadata Management**: Full support for XMP metadata and ICC color profiles.

## 📦 Installation

Add the following dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>io.github.pdfa3scribe</groupId>
    <artifactId>pdfa3scribe</artifactId>
    <version>1.1.0</version>
</dependency>
```

For Gradle:

```groovy
implementation 'io.github.pdfa3scribe:pdfa3scribe:1.1.0'
```

## 🛠️ Quick Start

### 1. Simple Content Writing

```java
import io.github.pdfa3scribe.api.ContentWriter;
import io.github.pdfa3scribe.api.PdfHelper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;

try (PDDocument document = new PDDocument()) {
    PDPage page = new PDPage();
    document.addPage(page);

    ContentWriter writer = PdfHelper.createWriter(document, page);
    writer.writeText("Hello, PDFA3Scribe!", 100, 700, 12);
    
    document.save("output.pdf");
}
```

### 2. Plotting JSON Data with YAML Layout

Define your layout in `layout.yaml`:

```yaml
blocks:
  - id: "header"
    type: "TEXT"
    position: { x: 50, y: 750 }
    content: "Invoice for {{customer_name}}"
    style: { fontSize: 18, fontStyle: "BOLD" }
```

Plot the data:

```java
import io.github.pdfa3scribe.api.ContentPlotter;
import io.github.pdfa3scribe.api.PdfHelper;

String jsonData = "{\"customer_name\": \"John Doe\"}";
ContentPlotter plotter = PdfHelper.createPlotter(writer);
plotter.plotData(jsonData, "path/to/layout.yaml");
```

### 3. PDF/A-3 Compliance

```java
import io.github.pdfa3scribe.api.A3ComplianceUtil;
import io.github.pdfa3scribe.api.A3Options;
import io.github.pdfa3scribe.api.PdfHelper;

A3Options options = new A3Options();
options.setDocumentType("Invoice.pdf");
options.setDocumentVersion("1.0");
options.setColorProfile(myColorProfile);
options.setIncludeXmlMetadata(true);
options.setEmbeddedFileBytes(xmlBytes);
options.setEmbeddedFileName("invoice.xml");
options.setEmbeddedFileType("application/xml");
options.setXmpTemplatePath("templates/metadata.xmp");

A3ComplianceUtil compliance = PdfHelper.createA3ComplianceUtil();
compliance.applyA3Compliance(document, options);
```

## 📖 Documentation

Detailed documentation on layout configuration, barcode types, and advanced plotting can be found in the [Wiki](https://github.com/pdfa3scribe/pdfa3scribe/wiki) (coming soon).

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---
Built with ❤️ by [PDFA3Scribe](https://github.com/pdfa3scribe)
