package com.example.resumetailor.api;

import com.example.resumetailor.model.Resume;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public class GenerateResumeRequest {
    private Resume resume;
    @JsonProperty("resume_text")
    @JsonAlias("resumeText")
    private String resumeText;
    @JsonProperty("job_description")
    @JsonAlias("jobDescription")
    private String jobDescription;
    @JsonProperty("job_url")
    @JsonAlias("jobUrl")
    private String jobUrl;
    @JsonProperty("source_resume_latex")
    @JsonAlias("sourceResumeLatex")
    private String sourceResumeLatex;

    public Resume getResume() {
        return resume;
    }

    public void setResume(Resume resume) {
        this.resume = resume;
    }

    public String getResumeText() {
        return resumeText;
    }

    public void setResumeText(String resumeText) {
        this.resumeText = resumeText;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getJobUrl() {
        return jobUrl;
    }

    public void setJobUrl(String jobUrl) {
        this.jobUrl = jobUrl;
    }

    public String getSourceResumeLatex() {
        return sourceResumeLatex;
    }

    public void setSourceResumeLatex(String sourceResumeLatex) {
        this.sourceResumeLatex = sourceResumeLatex;
    }
}
