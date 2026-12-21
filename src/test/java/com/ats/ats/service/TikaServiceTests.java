package com.ats.ats.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class TikaServiceTests {
    private final TikaService service = new TikaService();

    @Test
    void rejectsEmptyUploads() {
        MockMultipartFile file = new MockMultipartFile("file", "empty.pdf", "application/pdf", new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> service.extractText(file));
    }

    @Test
    void rejectsUploadsLargerThanTenMegabytesBeforeParsing() {
        byte[] oversized = new byte[(int) TikaService.MAX_FILE_BYTES + 1];
        MockMultipartFile file = new MockMultipartFile("file", "resume.pdf", "application/pdf", oversized);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.extractText(file));
        assertTrue(error.getMessage().contains("10 MB"));
    }

    @Test
    void rejectsContentThatIsNotPdfOrWordEvenIfTheClientClaimsItIsPdf() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "resume.pdf", "application/pdf", "not a PDF".getBytes()
        );
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.extractText(file));
        assertTrue(error.getMessage().contains("Unsupported file content"));
    }

    @Test
    void extractsTextFromARealPdf() throws Exception {
        byte[] pdf;
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            try (PDPageContentStream content = new PDPageContentStream(document, document.getPage(0))) {
                content.beginText();
                content.setFont(PDType1Font.HELVETICA, 12);
                content.newLineAtOffset(50, 700);
                content.showText("Resume engineer");
                content.endText();
            }
            document.save(output);
            pdf = output.toByteArray();
        }
        MockMultipartFile file = new MockMultipartFile("file", "resume.pdf", "application/pdf", pdf);
        assertTrue(service.extractText(file).contains("Resume engineer"));
    }
}
