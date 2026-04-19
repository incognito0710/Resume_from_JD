package com.example.resumetailor.service;

import com.example.resumetailor.model.JobAnalysis;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class JobAnalyzerServiceTest {

    private final JobAnalyzerService service = new JobAnalyzerService();

    @Test
    void extractsSkillsAndKeywords() {
        String jd = "Looking for Java Spring Boot engineer with Docker and AWS experience.";
        JobAnalysis analysis = service.analyze(jd);

        Assertions.assertTrue(analysis.getRequiredSkills().contains("java"));
        Assertions.assertTrue(analysis.getRequiredSkills().contains("spring boot"));
        Assertions.assertFalse(analysis.getKeywords().isEmpty());
    }
}
