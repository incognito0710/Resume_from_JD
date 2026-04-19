package com.example.resumetailor.api;

import java.util.List;
import java.util.Map;

public class GenerateResumeResponse {
    private String pdfUrl;
    private String outputId;
    private String latexSource;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;
    private String tailoringMode;
    private String policy;
    private List<String> protocolSteps;
    private Map<String, String> layoutConstants;
    private List<String> layoutRationale;
    private List<String> calibrationActions;
    private List<String> coverageReport;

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

    public String getTailoringMode() {
        return tailoringMode;
    }

    public void setTailoringMode(String tailoringMode) {
        this.tailoringMode = tailoringMode;
    }

    public String getPolicy() {
        return policy;
    }

    public void setPolicy(String policy) {
        this.policy = policy;
    }

    public List<String> getProtocolSteps() {
        return protocolSteps;
    }

    public void setProtocolSteps(List<String> protocolSteps) {
        this.protocolSteps = protocolSteps;
    }

    public Map<String, String> getLayoutConstants() {
        return layoutConstants;
    }

    public void setLayoutConstants(Map<String, String> layoutConstants) {
        this.layoutConstants = layoutConstants;
    }

    public List<String> getLayoutRationale() {
        return layoutRationale;
    }

    public void setLayoutRationale(List<String> layoutRationale) {
        this.layoutRationale = layoutRationale;
    }

    public List<String> getCalibrationActions() {
        return calibrationActions;
    }

    public void setCalibrationActions(List<String> calibrationActions) {
        this.calibrationActions = calibrationActions;
    }

    public List<String> getCoverageReport() {
        return coverageReport;
    }

    public void setCoverageReport(List<String> coverageReport) {
        this.coverageReport = coverageReport;
    }
}
