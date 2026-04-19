package com.example.resumetailor.api;

import java.util.List;

public class GenerateResumeFromPdfResponse {
    private String pdfUrl;
    private String texUrl;
    private String outputId;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;

    public String getPdfUrl() {
        return pdfUrl;
    }

    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public String getTexUrl() {
        return texUrl;
    }

    public void setTexUrl(String texUrl) {
        this.texUrl = texUrl;
    }

    public String getOutputId() {
        return outputId;
    }

    public void setOutputId(String outputId) {
        this.outputId = outputId;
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
