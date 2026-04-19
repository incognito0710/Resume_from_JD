package com.example.resumetailor.api;

import com.example.resumetailor.service.ResumeGenerationService;
import com.example.resumetailor.service.PdfResumeExtractorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping
public class ResumeController {

    private final ResumeGenerationService resumeGenerationService;
    private final PdfResumeExtractorService pdfResumeExtractorService;

    public ResumeController(ResumeGenerationService resumeGenerationService,
                            PdfResumeExtractorService pdfResumeExtractorService) {
        this.resumeGenerationService = resumeGenerationService;
        this.pdfResumeExtractorService = pdfResumeExtractorService;
    }

    @PostMapping("/generate-resume")
    public ResponseEntity<GenerateResumeResponse> generateResume(@Valid @RequestBody GenerateResumeRequest request) {
        return ResponseEntity.ok(resumeGenerationService.generate(request));
    }

    @PostMapping("/generate-resume-pdf")
    public ResponseEntity<GenerateResumeFromPdfResponse> generateResumeFromPdf(
            @RequestParam("resume_pdf") MultipartFile resumePdf,
            @RequestParam(value = "job_description", required = false) String jobDescription,
            @RequestParam(value = "job_url", required = false) String jobUrl) {

        GenerateResumeRequest request = new GenerateResumeRequest();
        request.setResume(pdfResumeExtractorService.extractResumeJson(resumePdf));
        request.setJobDescription(jobDescription);
        request.setJobUrl(jobUrl);

        GenerateResumeResponse response = resumeGenerationService.generate(request);
        GenerateResumeFromPdfResponse out = new GenerateResumeFromPdfResponse();
        out.setPdfUrl(response.getPdfUrl());
        out.setTexUrl(response.getPdfUrl().replace("resume.pdf", "resume.tex"));
        out.setOutputId(response.getOutputId());
        out.setMatchedKeywords(response.getMatchedKeywords());
        out.setMissingKeywords(response.getMissingKeywords());
        return ResponseEntity.ok(out);
    }

    @PostMapping("/parse-resume-pdf")
    public ResponseEntity<ParseResumePdfResponse> parseResumePdf(@RequestParam("resume_pdf") MultipartFile resumePdf) {
        ParseResumePdfResponse response = new ParseResumePdfResponse();
        response.setExtractedText(pdfResumeExtractorService.extractText(resumePdf));
        response.setResume(pdfResumeExtractorService.extractResumeJson(resumePdf));
        return ResponseEntity.ok(response);
    }
}
