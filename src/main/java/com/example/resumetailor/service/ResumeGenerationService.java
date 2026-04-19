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
    private final TailoringProtocolService tailoringProtocolService;
    private final LayoutConstantsService layoutConstantsService;
    private final PageCalibrationService pageCalibrationService;
    private final LatexGeneratorService latexGeneratorService;
    private final PdfBuilderService pdfBuilderService;
    private final FileTokenService fileTokenService;
    private final AppProperties appProperties;

    public ResumeGenerationService(JobScraperService jobScraperService,
                                   ResumeParserService resumeParserService,
                                   RuleBasedResumeTextParser ruleBasedResumeTextParser,
                                   JobAnalyzerService jobAnalyzerService,
                                   TailoringEngineService tailoringEngineService,
                                   TailoringProtocolService tailoringProtocolService,
                                   LayoutConstantsService layoutConstantsService,
                                   PageCalibrationService pageCalibrationService,
                                   LatexGeneratorService latexGeneratorService,
                                   PdfBuilderService pdfBuilderService,
                                   FileTokenService fileTokenService,
                                   AppProperties appProperties) {
        this.jobScraperService = jobScraperService;
        this.resumeParserService = resumeParserService;
        this.ruleBasedResumeTextParser = ruleBasedResumeTextParser;
        this.jobAnalyzerService = jobAnalyzerService;
        this.tailoringEngineService = tailoringEngineService;
        this.tailoringProtocolService = tailoringProtocolService;
        this.layoutConstantsService = layoutConstantsService;
        this.pageCalibrationService = pageCalibrationService;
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
        LayoutConstants constants = layoutConstantsService.loadConstants();
        PageCalibrationService.CalibrationResult calibration = pageCalibrationService.calibrate(tailored.getTailoredResume());

        String latex = latexGeneratorService.generate(calibration.resume(), constants);
        Path pdfPath = pdfBuilderService.compileLatexToPdf(latex, Path.of(appProperties.getOutputDir()));
        String outputId = pdfBuilderService.resolveOutputId(pdfPath);
        String token = fileTokenService.createToken(outputId);

        GenerateResumeResponse response = new GenerateResumeResponse();
        response.setPdfUrl("/files/" + token + "/resume.pdf");
        response.setOutputId(outputId);
        response.setLatexSource(latex);
        response.setMatchedKeywords(tailored.getMatchedKeywords());
        response.setMissingKeywords(tailored.getMissingKeywords());
        response.setTailoringMode("targeted-minimal-edits");
        response.setPolicy(tailoringProtocolService.corePolicy());
        response.setProtocolSteps(tailoringProtocolService.workflowSteps());
        response.setLayoutConstants(constants.toMap());
        response.setLayoutRationale(layoutConstantsService.rationale());
        response.setCalibrationActions(calibration.actions());
        response.setCoverageReport(tailoringEngineService.coverageReport());
        return response;
    }

    private Resume resolveResume(GenerateResumeRequest request) {
        if (request.getResume() != null) {
            return request.getResume();
        }
        if (request.getSourceResumeLatex() != null && !request.getSourceResumeLatex().isBlank()) {
            return ruleBasedResumeTextParser.parse(request.getSourceResumeLatex());
        }
        if (request.getResumeText() != null && !request.getResumeText().isBlank()) {
            return ruleBasedResumeTextParser.parse(request.getResumeText());
        }
        throw new IllegalArgumentException("Either resume JSON, source_resume_latex, or resumeText must be provided");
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
