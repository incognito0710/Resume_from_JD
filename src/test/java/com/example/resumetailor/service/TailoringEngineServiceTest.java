package com.example.resumetailor.service;

import com.example.resumetailor.model.JobAnalysis;
import com.example.resumetailor.model.Resume;
import com.example.resumetailor.model.TailoringResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class TailoringEngineServiceTest {

    private final TailoringEngineService service = new TailoringEngineService();

    @Test
    void computesMatchedAndMissingKeywords() {
        Resume resume = new Resume();
        resume.setSkills(List.of("Java", "Spring Boot", "MySQL"));

        JobAnalysis analysis = new JobAnalysis();
        analysis.setRequiredSkills(List.of("java", "docker"));
        analysis.setKeywords(List.of("java", "docker", "microservices"));

        TailoringResult result = service.tailor(resume, analysis);

        Assertions.assertTrue(result.getMatchedKeywords().contains("java"));
        Assertions.assertTrue(result.getMissingKeywords().contains("docker"));
    }
}
