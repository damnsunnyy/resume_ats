package com.ats.ats.service;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

@Service
public class TikaService {
    public static final long MAX_FILE_BYTES = 10L * 1024 * 1024;
    public static final int MAX_EXTRACTED_CHARACTERS = 100_000;

    private static final Set<String> SUPPORTED_TYPES = Set.of(
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    public String extractText(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Choose a non-empty PDF or Word document.");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new IllegalArgumentException("Resume files must be 10 MB or smaller.");
        }

        Tika tika = new Tika();
        final String detectedType;
        try (InputStream input = file.getInputStream()) {
            detectedType = tika.detect(input);
        }
        if (!SUPPORTED_TYPES.contains(detectedType)) {
            throw new IllegalArgumentException("Unsupported file content. Upload a PDF or Word document.");
        }

        AutoDetectParser parser = new AutoDetectParser();
        BodyContentHandler handler = new BodyContentHandler(MAX_EXTRACTED_CHARACTERS);
        try (InputStream input = file.getInputStream()) {
            parser.parse(input, handler, new Metadata(), new ParseContext());
        } catch (SAXException exception) {
            throw new IllegalArgumentException(
                "Resume text exceeds the 100,000-character processing limit or could not be parsed.",
                exception
            );
        }
        return handler.toString();
    }
}
