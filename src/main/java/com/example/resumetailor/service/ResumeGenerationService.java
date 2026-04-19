package com.example.resumetailor.service;

import com.example.resumetailor.api.GenerateResumeRequest;
import com.example.resumetailor.api.GenerateResumeResponse;
import com.example.resumetailor.config.AppProperties;
import com.example.resumetailor.model.JobAnalysis;
import com.example.resumetailor.model.Resume;
import com.example.resumetailor.model.TailoringResult;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

@Service
public class ResumeGenerationService {

    private final JobScraperService jobScraperService;
    private final ResumeParserService resumeParserService;
    private final RuleBasedResumeTextParser ruleBasedResumeTextParser;
    private final JobAnalyzerService jobAnalyzerService;
    private final TailoringEngineService tailoringEngineService;
    private final LlmTailoringService llmTailoringService;
    private final LatexGeneratorService latexGeneratorService;
    private final PdfBuilderService pdfBuilderService;
    private final FileTokenService fileTokenService;
    private final AppProperties appProperties;

    public ResumeGenerationService(JobScraperService jobScraperService,
                                   ResumeParserService resumeParserService,
                                   RuleBasedResumeTextParser ruleBasedResumeTextParser,
                                   JobAnalyzerService jobAnalyzerService,
                                   TailoringEngineService tailoringEngineService,
                                   LlmTailoringService llmTailoringService,
                                   LatexGeneratorService latexGeneratorService,
                                   PdfBuilderService pdfBuilderService,
                                   FileTokenService fileTokenService,
                                   AppProperties appProperties) {
        this.jobScraperService = jobScraperService;
        this.resumeParserService = resumeParserService;
        this.ruleBasedResumeTextParser = ruleBasedResumeTextParser;
        this.jobAnalyzerService = jobAnalyzerService;
        this.tailoringEngineService = tailoringEngineService;
        this.llmTailoringService = llmTailoringService;
        this.latexGeneratorService = latexGeneratorService;
        this.pdfBuilderService = pdfBuilderService;
        this.fileTokenService = fileTokenService;
        this.appProperties = appProperties;
    }

    public GenerateResumeResponse generate(GenerateResumeRequest request) {
        Resume baseResume = resolveResume(request);
        String jobDescription = resolveJobDescription(request);

        Resume parsedResume = resumeParserService.parse(baseResume);
        JobAnalysis analysis = jobAnalyzerService.analyze(jobDescription);
        TailoringResult tailored = tailoringEngineService.tailor(parsedResume, analysis);
        Resume llmTailored = llmTailoringService.applyLlmLikeRewrite(tailored.getTailoredResume(), analysis);

        String latex = latexGeneratorService.generate(llmTailored);
        Path pdfPath = pdfBuilderService.compileLatexToPdf(latex, Path.of(appProperties.getOutputDir()));
        String outputId = pdfBuilderService.resolveOutputId(pdfPath);
        String token = fileTokenService.createToken(outputId);

        GenerateResumeResponse response = new GenerateResumeResponse();
        response.setPdfUrl("/files/" + token + "/resume.pdf");
        response.setOutputId(outputId);
        response.setLatexSource(latex);
        response.setMatchedKeywords(tailored.getMatchedKeywords());
        response.setMissingKeywords(tailored.getMissingKeywords());
        return response;
    }

    private Resume resolveResume(GenerateResumeRequest request) {
        if (request.getResume() != null) {
            return request.getResume();
        }
        if (request.getResumeText() != null && !request.getResumeText().isBlank()) {
            return ruleBasedResumeTextParser.parse(request.getResumeText());
        }
        throw new IllegalArgumentException("Either resume JSON or resumeText must be provided");
    }

    private String resolveJobDescription(GenerateResumeRequest request) {
        if (request.getJobDescription() != null && !request.getJobDescription().isBlank()) {
            return request.getJobDescription();
        }
        if (request.getJobUrl() != null && !request.getJobUrl().isBlank()) {
            return jobScraperService.scrape(request.getJobUrl());
        }
        throw new IllegalArgumentException("Either job_description or job_url must be provided");
    }
}
