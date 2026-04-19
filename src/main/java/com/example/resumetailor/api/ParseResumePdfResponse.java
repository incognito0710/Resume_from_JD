package com.example.resumetailor.api;

import com.example.resumetailor.model.Resume;

public class ParseResumePdfResponse {
    private Resume resume;
    private String extractedText;

    public Resume getResume() {
        return resume;
    }

    public void setResume(Resume resume) {
        this.resume = resume;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }
}
