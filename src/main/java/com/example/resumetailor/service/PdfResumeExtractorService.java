package com.example.resumetailor.service;

import com.example.resumetailor.model.Resume;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class PdfResumeExtractorService {

    private final RuleBasedResumeTextParser ruleBasedResumeTextParser;

    public PdfResumeExtractorService(RuleBasedResumeTextParser ruleBasedResumeTextParser) {
        this.ruleBasedResumeTextParser = ruleBasedResumeTextParser;
    }

    public String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Resume PDF file is required");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!name.endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF resume files are supported");
        }
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            if (text == null || text.isBlank()) {
                throw new IllegalArgumentException("Could not extract text from PDF. Try a text-based PDF.");
            }
            return text;
        } catch (IOException ex) {
            throw new IllegalArgumentException("Failed to read resume PDF: " + ex.getMessage(), ex);
        }
    }

    public Resume extractResumeJson(MultipartFile file) {
        String text = extractText(file);
        Resume parsed = ruleBasedResumeTextParser.parse(text);
        if (parsed.getName() == null || parsed.getName().isBlank()) {
            throw new IllegalArgumentException("Cannot read \"" + safeName(file) + "\" (this model does not support pdf input). Use source_resume_latex, resume JSON, or extracted text path.");
        }
        return parsed;
    }

    private String safeName(MultipartFile file) {
        String name = file == null ? null : file.getOriginalFilename();
        return name == null || name.isBlank() ? "resume.pdf" : name;
    }
}
