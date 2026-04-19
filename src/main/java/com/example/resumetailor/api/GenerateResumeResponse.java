package com.example.resumetailor.api;

import java.util.List;

public class GenerateResumeResponse {
    private String pdfUrl;
    private String outputId;
    private String latexSource;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;

    public String getPdfUrl() {
        return pdfUrl;
    }

    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public String getOutputId() {
        return outputId;
    }

    public void setOutputId(String outputId) {
        this.outputId = outputId;
    }

    public String getLatexSource() {
        return latexSource;
    }

    public void setLatexSource(String latexSource) {
        this.latexSource = latexSource;
    }

    public List<String> getMatchedKeywords() {
        return matchedKeywords;
    }

    public void setMatchedKeywords(List<String> matchedKeywords) {
        this.matchedKeywords = matchedKeywords;
    }

    public List<String> getMissingKeywords() {
        return missingKeywords;
    }

    public void setMissingKeywords(List<String> missingKeywords) {
        this.missingKeywords = missingKeywords;
    }
}
