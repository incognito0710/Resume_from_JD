package com.example.resumetailor.service;

import com.example.resumetailor.model.Experience;
import com.example.resumetailor.model.JobAnalysis;
import com.example.resumetailor.model.Project;
import com.example.resumetailor.model.Resume;
import com.example.resumetailor.model.TailoringResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TailoringEngineService {

    private final List<String> lastCoverageReport = new ArrayList<>();

    public TailoringResult tailor(Resume baseResume, JobAnalysis analysis) {
        Resume tailored = deepCopyResume(baseResume);

        KeywordCoverage coverage = analyzeCoverage(tailored, analysis);
        synchronized (lastCoverageReport) {
            lastCoverageReport.clear();
            coverage.getPresentKeywords().forEach(k -> lastCoverageReport.add("[PRESENT] " + k));
            coverage.getMissingKeywords().forEach(k -> lastCoverageReport.add("[MISSING] " + k));
        }

        tailored.setSummary(rewriteSummaryMinimal(tailored.getSummary(), coverage.getPresentKeywords()));
        tailored.setSkills(prioritizeSkills(tailored.getSkills(), coverage.getPresentKeywords()));
        tailored.setExperience(rankAndRewriteExperienceMinimal(tailored.getExperience(), coverage));
        tailored.setProjects(rankAndRewriteProjectsMinimal(tailored.getProjects(), coverage));

        TailoringResult result = new TailoringResult();
        result.setTailoredResume(tailored);
        result.setMatchedKeywords(coverage.getPresentKeywords());
        result.setPresentKeywords(coverage.getPresentKeywords());
        result.setMissingKeywords(coverage.getMissingKeywords());
        return result;
    }

    private Resume deepCopyResume(Resume source) {
        Resume copy = new Resume();
        copy.setName(source.getName());
        copy.setEmail(source.getEmail());
        copy.setPhone(source.getPhone());
        copy.setLocation(source.getLocation());
        copy.setSummary(source.getSummary());
        copy.setSkills(new ArrayList<>(source.getSkills()));

        List<Experience> experiences = new ArrayList<>();
        for (Experience item : source.getExperience()) {
            Experience newItem = new Experience();
            newItem.setTitle(item.getTitle());
            newItem.setCompany(item.getCompany());
            newItem.setDuration(item.getDuration());
            newItem.setBullets(new ArrayList<>(item.getBullets()));
            newItem.setTechnologies(new ArrayList<>(item.getTechnologies()));
            experiences.add(newItem);
        }
        copy.setExperience(experiences);

        List<Project> projects = new ArrayList<>();
        for (Project item : source.getProjects()) {
            Project newItem = new Project();
            newItem.setName(item.getName());
            newItem.setDescription(item.getDescription());
            newItem.setBullets(new ArrayList<>(item.getBullets()));
            newItem.setTechnologies(new ArrayList<>(item.getTechnologies()));
            projects.add(newItem);
        }
        copy.setProjects(projects);
        copy.setEducation(new ArrayList<>(source.getEducation()));
        return copy;
    }

    private List<String> lowercaseList(List<String> values) {
        return values.stream().map(v -> v.toLowerCase(Locale.ROOT)).toList();
    }

    private List<String> prioritizeSkills(List<String> skills, List<String> presentKeywords) {
        Set<String> keywordSet = new LinkedHashSet<>(lowercaseList(presentKeywords));
        return skills.stream()
                .sorted((a, b) -> Boolean.compare(keywordSet.contains(b.toLowerCase(Locale.ROOT)), keywordSet.contains(a.toLowerCase(Locale.ROOT))))
                .toList();
    }

    private List<Experience> rankAndRewriteExperienceMinimal(List<Experience> source, KeywordCoverage coverage) {
        return source.stream()
                .sorted((a, b) -> Double.compare(scoreExperience(b, coverage), scoreExperience(a, coverage)))
                .limit(4)
                .map(item -> rewriteExperienceMinimal(item, coverage))
                .collect(Collectors.toList());
    }

    private double scoreExperience(Experience experience, KeywordCoverage coverage) {
        String text = String.join(" ", experience.getBullets()) + " " + String.join(" ", experience.getTechnologies());
        String target = String.join(" ", coverage.getJobKeywords());
        return TextMatchUtil.overlapScore(text, target);
    }

    private Experience rewriteExperienceMinimal(Experience experience, KeywordCoverage coverage) {
        List<String> rewritten = experience.getBullets().stream()
                .map(bullet -> rewriteBulletMinimal(bullet, coverage.getPresentKeywords()))
                .limit(4)
                .toList();
        experience.setBullets(rewritten);
        return experience;
    }

    private List<Project> rankAndRewriteProjectsMinimal(List<Project> source, KeywordCoverage coverage) {
        return source.stream()
                .sorted((a, b) -> Double.compare(scoreProject(b, coverage), scoreProject(a, coverage)))
                .limit(3)
                .map(item -> rewriteProjectMinimal(item, coverage))
                .collect(Collectors.toList());
    }

    private double scoreProject(Project project, KeywordCoverage coverage) {
        String text = String.join(" ", project.getBullets()) + " " + project.getDescription();
        String target = String.join(" ", coverage.getJobKeywords());
        return TextMatchUtil.overlapScore(text, target);
    }

    private Project rewriteProjectMinimal(Project project, KeywordCoverage coverage) {
        List<String> rewritten = project.getBullets().stream()
                .map(bullet -> rewriteBulletMinimal(bullet, coverage.getPresentKeywords()))
                .limit(3)
                .toList();
        project.setBullets(rewritten);
        return project;
    }

    private String rewriteBulletMinimal(String bullet, List<String> presentKeywords) {
        if (bullet == null || bullet.isBlank()) {
            return bullet;
        }
        String lower = bullet.toLowerCase(Locale.ROOT);
        for (String keyword : presentKeywords) {
            if (lower.contains(keyword.toLowerCase(Locale.ROOT))) {
                return bullet;
            }
        }
        for (String keyword : presentKeywords) {
            if (keyword.length() > 3 && hasHonestBasis(bullet, keyword)) {
                return injectKeyword(bullet, keyword);
            }
        }
        return bullet;
    }

    private String rewriteSummaryMinimal(String summary, List<String> presentKeywords) {
        if (summary == null || summary.isBlank()) {
            return summary;
        }
        List<String> top = presentKeywords.stream().limit(5).toList();
        if (top.isEmpty()) {
            return summary;
        }
        String lowerSummary = summary.toLowerCase(Locale.ROOT);
        boolean alreadyFrontLoaded = top.stream().allMatch(k -> lowerSummary.contains(k.toLowerCase(Locale.ROOT)));
        if (alreadyFrontLoaded) {
            return summary;
        }
        return summary;
    }

    private boolean hasHonestBasis(String bullet, String keyword) {
        Set<String> bulletTokens = TextMatchUtil.tokenize(bullet);
        Set<String> keywordTokens = TextMatchUtil.tokenize(keyword);
        return keywordTokens.stream().anyMatch(bulletTokens::contains);
    }

    private String injectKeyword(String bullet, String keyword) {
        if (bullet.endsWith(".")) {
            return bullet.substring(0, bullet.length() - 1) + " using " + keyword + ".";
        }
        return bullet + " using " + keyword;
    }

    private KeywordCoverage analyzeCoverage(Resume resume, JobAnalysis analysis) {
        Set<String> resumeTextTokens = new LinkedHashSet<>();
        resumeTextTokens.addAll(lowercaseList(resume.getSkills()));
        resume.getExperience().forEach(e -> {
            resumeTextTokens.addAll(lowercaseList(e.getTechnologies()));
            e.getBullets().forEach(b -> resumeTextTokens.addAll(TextMatchUtil.tokenize(b)));
        });
        resume.getProjects().forEach(p -> {
            resumeTextTokens.addAll(lowercaseList(p.getTechnologies()));
            p.getBullets().forEach(b -> resumeTextTokens.addAll(TextMatchUtil.tokenize(b)));
            resumeTextTokens.addAll(TextMatchUtil.tokenize(p.getDescription()));
        });
        resumeTextTokens.addAll(TextMatchUtil.tokenize(resume.getSummary()));

        List<String> jdKeywords = analysis.getKeywords().stream().map(k -> k.toLowerCase(Locale.ROOT)).toList();
        List<String> present = jdKeywords.stream()
                .filter(k -> resumeTextTokens.contains(k) || overlapsTokens(k, resumeTextTokens))
                .distinct()
                .toList();
        List<String> missing = jdKeywords.stream()
                .filter(k -> !present.contains(k))
                .distinct()
                .toList();

        return new KeywordCoverage(jdKeywords, present, missing);
    }

    private boolean overlapsTokens(String keyword, Set<String> resumeTextTokens) {
        Set<String> keywordTokens = TextMatchUtil.tokenize(keyword);
        return keywordTokens.stream().anyMatch(resumeTextTokens::contains);
    }

    private static final class KeywordCoverage {
        private final List<String> jobKeywords;
        private final List<String> presentKeywords;
        private final List<String> missingKeywords;

        private KeywordCoverage(List<String> jobKeywords, List<String> presentKeywords, List<String> missingKeywords) {
            this.jobKeywords = jobKeywords;
            this.presentKeywords = presentKeywords;
            this.missingKeywords = missingKeywords;
        }

        public List<String> getJobKeywords() {
            return jobKeywords;
        }

        public List<String> getPresentKeywords() {
            return presentKeywords;
        }

        public List<String> getMissingKeywords() {
            return missingKeywords;
        }
    }

    public List<String> coverageReport() {
        synchronized (lastCoverageReport) {
            return new ArrayList<>(lastCoverageReport);
        }
    }
}
