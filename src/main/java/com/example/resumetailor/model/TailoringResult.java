package com.example.resumetailor.model;

import java.util.ArrayList;
import java.util.List;

public class TailoringResult {
    private Resume tailoredResume;
    private List<String> matchedKeywords = new ArrayList<>();
    private List<String> missingKeywords = new ArrayList<>();
    private List<String> presentKeywords = new ArrayList<>();

    public Resume getTailoredResume() {
        return tailoredResume;
    }

    public void setTailoredResume(Resume tailoredResume) {
        this.tailoredResume = tailoredResume;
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

    public List<String> getPresentKeywords() {
        return presentKeywords;
    }

    public void setPresentKeywords(List<String> presentKeywords) {
        this.presentKeywords = presentKeywords;
    }
}
