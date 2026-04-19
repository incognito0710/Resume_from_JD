package com.example.resumetailor.cli;

import com.example.resumetailor.api.GenerateResumeRequest;
import com.example.resumetailor.api.GenerateResumeResponse;
import com.example.resumetailor.model.Resume;
import com.example.resumetailor.service.ResumeGenerationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

@Component
public class ResumeTailorCli implements CommandLineRunner {

    private final ResumeGenerationService generationService;
    private final ObjectMapper objectMapper;

    public ResumeTailorCli(ResumeGenerationService generationService, ObjectMapper objectMapper) {
        this.generationService = generationService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!contains(args, "--cli")) {
            return;
        }

        String resumePath = readArg(args, "--resume");
        String jobPath = readArg(args, "--job");
        if (resumePath == null || jobPath == null) {
            throw new IllegalArgumentException("Usage: --cli --resume <resume.json|txt> --job <job.txt>");
        }

        Path resumeFile = Paths.get(resumePath);
        Path jobFile = Paths.get(jobPath);
        if (!Files.exists(resumeFile) || !Files.exists(jobFile)) {
            throw new IllegalArgumentException("Resume or job file does not exist");
        }

        GenerateResumeRequest request = new GenerateResumeRequest();
        if (resumePath.toLowerCase().endsWith(".json")) {
            Resume resume = objectMapper.readValue(Files.readString(resumeFile), Resume.class);
            request.setResume(resume);
        } else {
            request.setResumeText(Files.readString(resumeFile));
        }
        request.setJobDescription(Files.readString(jobFile));

        GenerateResumeResponse response = generationService.generate(request);
        System.out.println("PDF: " + response.getPdfUrl());
        System.out.println("Matched keywords: " + response.getMatchedKeywords());
    }

    private boolean contains(String[] args, String key) {
        return Arrays.asList(args).contains(key);
    }

    private String readArg(String[] args, String key) {
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals(key)) {
                return args[i + 1];
            }
        }
        return null;
    }
}
