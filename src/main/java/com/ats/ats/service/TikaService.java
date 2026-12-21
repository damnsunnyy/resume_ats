package com.ats.ats.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

        try (InputStream input = file.getInputStream()) {
            return tika.parseToString(input, MAX_EXTRACTED_CHARACTERS);
        }
    }
}
