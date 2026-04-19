package com.example.resumetailor.service;

import com.example.resumetailor.model.Resume;
import org.springframework.stereotype.Service;

@Service
public class ResumeParserService {

    private static final String POLICY = "You are a professional resume tailoring agent. Your job is NOT to generate a resume from scratch. " +
            "Your job is to take an existing resume and make targeted, minimal edits to tailor it for a specific job description. " +
            "You must preserve all original data (name, education, projects, achievements, certifications) exactly as provided — " +
            "do not invent, rename, or replace any existing content.";

    public Resume parse(Resume baseResume) {
        if (baseResume == null) {
            throw new IllegalArgumentException("Resume cannot be null");
        }
        return baseResume;
    }

    public String policy() {
        return POLICY;
    }
}
