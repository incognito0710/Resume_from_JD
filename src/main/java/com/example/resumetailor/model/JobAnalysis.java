package com.example.resumetailor.model;

import java.util.ArrayList;
import java.util.List;

public class JobAnalysis {
    private List<String> requiredSkills = new ArrayList<>();
    private List<String> keywords = new ArrayList<>();
    private List<String> responsibilities = new ArrayList<>();

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(List<String> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public List<String> getResponsibilities() {
        return responsibilities;
    }

    public void setResponsibilities(List<String> responsibilities) {
        this.responsibilities = responsibilities;
    }
}
