package com.example.resumetailor.service;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TailoringProtocolService {

    public String corePolicy() {
        return "You are a professional resume tailoring agent. Your job is NOT to generate a resume from scratch. " +
                "Your job is to take an existing resume and make targeted, minimal edits to tailor it for a specific job description. " +
                "You must preserve all original data (name, education, projects, achievements, certifications) exactly as provided — " +
                "do not invent, rename, or replace any existing content.";
    }

    public List<String> workflowSteps() {
        return List.of(
                "STEP 1 — RESEARCH: derive layout constants for 1-page ATS-safe resumes.",
                "STEP 2 — EXTRACT: parse source resume fields exactly with no guessing.",
                "STEP 3 — JD KEYWORD ANALYSIS: mark PRESENT/MISSING keyword mapping.",
                "STEP 4 — TARGETED EDITS ONLY: minimal rewording, no fabricated data.",
                "STEP 5 — LAYOUT CALIBRATION: adjust spacing constants for one page.",
                "STEP 6 — COMPILE AND RENDER: compile twice and verify output PDF exists."
        );
    }
}
