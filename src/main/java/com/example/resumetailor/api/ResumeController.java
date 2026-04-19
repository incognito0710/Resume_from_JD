package com.example.resumetailor.api;

import com.example.resumetailor.service.ResumeGenerationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class ResumeController {

    private final ResumeGenerationService resumeGenerationService;

    public ResumeController(ResumeGenerationService resumeGenerationService) {
        this.resumeGenerationService = resumeGenerationService;
    }

    @PostMapping("/generate-resume")
    public ResponseEntity<GenerateResumeResponse> generateResume(@Valid @RequestBody GenerateResumeRequest request) {
        return ResponseEntity.ok(resumeGenerationService.generate(request));
    }
}
