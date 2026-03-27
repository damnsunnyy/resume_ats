package com.ats.ats.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;

import java.io.IOException;

@Service
public class ResumeService {

    public String extractText(MultipartFile file) throws IOException {
        PDDocument document = PDDocument.load(file.getInputStream());
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();
        return text;
    }

    public List<String> extractSkills(String text) {

    List<String> knownSkills = List.of(
            "java",
            "spring",
            "mysql",
            "html",
            "css",
            "javascript",
            "wordpress",
            "php"
    );

    List<String> foundSkills = new ArrayList<>();

    text = text.toLowerCase();

    for (String skill : knownSkills) {
        if (text.contains(skill)) {
            foundSkills.add(skill);
        }
    }

    return foundSkills;
}

}
