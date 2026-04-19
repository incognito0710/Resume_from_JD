package com.example.resumetailor.service;

import com.example.resumetailor.model.Experience;
import com.example.resumetailor.model.JobAnalysis;
import com.example.resumetailor.model.Project;
import com.example.resumetailor.model.Resume;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LlmTailoringService {

    public Resume applyLlmLikeRewrite(Resume resume, JobAnalysis analysis) {
        Resume rewritten = copyResume(resume);
        Set<String> keywords = analysis.getKeywords().stream()
                .map(k -> k.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        rewritten.setSummary(rewriteSummary(resume.getSummary(), analysis));
        rewritten.setExperience(rewriteExperience(resume.getExperience(), keywords));
        rewritten.setProjects(rewriteProjects(resume.getProjects(), keywords));
        return rewritten;
    }

    private Resume copyResume(Resume source) {
        Resume copy = new Resume();
        copy.setName(source.getName());
        copy.setEmail(source.getEmail());
        copy.setPhone(source.getPhone());
        copy.setLocation(source.getLocation());
        copy.setSummary(source.getSummary());
        copy.setSkills(new ArrayList<>(source.getSkills()));
        copy.setEducation(new ArrayList<>(source.getEducation()));

        List<Experience> experiences = new ArrayList<>();
        for (Experience e : source.getExperience()) {
            Experience x = new Experience();
            x.setTitle(e.getTitle());
            x.setCompany(e.getCompany());
            x.setDuration(e.getDuration());
            x.setTechnologies(new ArrayList<>(e.getTechnologies()));
            x.setBullets(new ArrayList<>(e.getBullets()));
            experiences.add(x);
        }
        copy.setExperience(experiences);

        List<Project> projects = new ArrayList<>();
        for (Project p : source.getProjects()) {
            Project x = new Project();
            x.setName(p.getName());
            x.setDescription(p.getDescription());
            x.setTechnologies(new ArrayList<>(p.getTechnologies()));
            x.setBullets(new ArrayList<>(p.getBullets()));
            projects.add(x);
        }
        copy.setProjects(projects);
        return copy;
    }

    private String rewriteSummary(String summary, JobAnalysis analysis) {
        String base = summary == null ? "" : summary.trim();
        List<String> top = analysis.getRequiredSkills().stream().limit(4).toList();
        if (base.isBlank()) {
            if (top.isEmpty()) {
                return "Software engineer focused on reliable backend delivery and measurable impact.";
            }
            return "Software engineer with hands-on experience in " + String.join(", ", top) + ".";
        }
        if (top.isEmpty()) {
            return base;
        }
        return base + " Focus areas aligned to role requirements: " + String.join(", ", top) + ".";
    }

    private List<Experience> rewriteExperience(List<Experience> experience, Set<String> keywords) {
        for (Experience item : experience) {
            List<String> rewritten = item.getBullets().stream()
                    .map(b -> refineBullet(b, keywords))
                    .limit(4)
                    .toList();
            item.setBullets(rewritten);
        }
        return experience;
    }

    private List<Project> rewriteProjects(List<Project> projects, Set<String> keywords) {
        for (Project item : projects) {
            List<String> rewritten = item.getBullets().stream()
                    .map(b -> refineBullet(b, keywords))
                    .limit(3)
                    .toList();
            item.setBullets(rewritten);
        }
        return projects;
    }

    private String refineBullet(String bullet, Set<String> keywords) {
        String b = bullet == null ? "" : bullet.trim();
        if (b.isBlank()) {
            return b;
        }
        String lower = b.toLowerCase(Locale.ROOT);
        boolean hasKeyword = keywords.stream().anyMatch(lower::contains);
        if (hasKeyword) {
            return normalizeSentence(b);
        }
        String keyword = keywords.stream().filter(k -> k.length() > 3).findFirst().orElse("core backend practices");
        String rewritten = "Delivered " + b.toLowerCase(Locale.ROOT) + " using " + keyword;
        return normalizeSentence(rewritten);
    }

    private String normalizeSentence(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return trimmed;
        }
        String withCap = Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1);
        return withCap.endsWith(".") ? withCap : withCap + ".";
    }
}
