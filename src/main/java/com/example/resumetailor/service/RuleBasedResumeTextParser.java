package com.example.resumetailor.service;

import com.example.resumetailor.model.Education;
import com.example.resumetailor.model.Experience;
import com.example.resumetailor.model.Project;
import com.example.resumetailor.model.Resume;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
public class RuleBasedResumeTextParser {

    public Resume parse(String resumeText) {
        Resume resume = new Resume();
        if (resumeText == null || resumeText.isBlank()) {
            return resume;
        }

        String[] lines = resumeText.split("\\r?\\n");
        if (lines.length > 0) {
            resume.setName(lines[0].trim());
        }

        resume.setSummary(firstNonEmptyParagraph(lines));
        resume.setSkills(extractSkills(lines));
        resume.setExperience(extractExperience(lines));
        resume.setProjects(extractProjects(lines));
        resume.setEducation(extractEducation(lines));
        return resume;
    }

    private String firstNonEmptyParagraph(String[] lines) {
        return Arrays.stream(lines)
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .skip(1)
                .findFirst()
                .orElse("");
    }

    private List<String> extractSkills(String[] lines) {
        return Arrays.stream(lines)
                .map(String::trim)
                .filter(line -> line.toLowerCase(Locale.ROOT).contains("skills"))
                .flatMap(line -> Arrays.stream(line.split(":", 2)))
                .skip(1)
                .flatMap(line -> Arrays.stream(line.split(",")))
                .map(String::trim)
                .filter(token -> !token.isBlank())
                .distinct()
                .toList();
    }

    private List<Experience> extractExperience(String[] lines) {
        List<Experience> experiences = new ArrayList<>();
        Experience current = null;
        boolean inSection = false;

        for (String raw : lines) {
            String line = raw.trim();
            String lower = line.toLowerCase(Locale.ROOT);
            if (lower.contains("experience")) {
                inSection = true;
                continue;
            }
            if (inSection && isSectionHeader(lower) && !lower.contains("experience")) {
                break;
            }
            if (!inSection || line.isBlank()) {
                continue;
            }
            if (!line.startsWith("-") && !line.startsWith("*")) {
                if (current != null) {
                    experiences.add(current);
                }
                current = new Experience();
                current.setTitle(line);
                current.setCompany("");
                current.setDuration("");
            } else if (current != null) {
                current.getBullets().add(line.substring(1).trim());
            }
        }
        if (current != null) {
            experiences.add(current);
        }
        return experiences;
    }

    private List<Project> extractProjects(String[] lines) {
        List<Project> projects = new ArrayList<>();
        Project current = null;
        boolean inSection = false;

        for (String raw : lines) {
            String line = raw.trim();
            String lower = line.toLowerCase(Locale.ROOT);
            if (lower.contains("project")) {
                inSection = true;
                continue;
            }
            if (inSection && isSectionHeader(lower) && !lower.contains("project")) {
                break;
            }
            if (!inSection || line.isBlank()) {
                continue;
            }
            if (!line.startsWith("-") && !line.startsWith("*")) {
                if (current != null) {
                    projects.add(current);
                }
                current = new Project();
                current.setName(line);
                current.setDescription("");
            } else if (current != null) {
                current.getBullets().add(line.substring(1).trim());
            }
        }
        if (current != null) {
            projects.add(current);
        }
        return projects;
    }

    private List<Education> extractEducation(String[] lines) {
        List<Education> educationList = new ArrayList<>();
        boolean inSection = false;
        for (String raw : lines) {
            String line = raw.trim();
            String lower = line.toLowerCase(Locale.ROOT);
            if (lower.contains("education")) {
                inSection = true;
                continue;
            }
            if (inSection && isSectionHeader(lower) && !lower.contains("education")) {
                break;
            }
            if (!inSection || line.isBlank()) {
                continue;
            }
            Education education = new Education();
            education.setDegree(line);
            education.setInstitution("");
            education.setYear("");
            educationList.add(education);
        }
        return educationList;
    }

    private boolean isSectionHeader(String lowerLine) {
        return lowerLine.matches("^(summary|skills|experience|projects|education|certifications).*");
    }
}
