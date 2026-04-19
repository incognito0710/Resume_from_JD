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

    public TailoringResult tailor(Resume baseResume, JobAnalysis analysis) {
        Resume tailored = deepCopyResume(baseResume);

        Set<String> resumeSkills = new LinkedHashSet<>(lowercaseList(tailored.getSkills()));
        Set<String> jobSkills = new LinkedHashSet<>(lowercaseList(analysis.getRequiredSkills()));

        List<String> matched = jobSkills.stream().filter(resumeSkills::contains).toList();
        List<String> missing = jobSkills.stream().filter(skill -> !resumeSkills.contains(skill)).toList();

        tailored.setSkills(prioritizeSkills(tailored.getSkills(), analysis.getKeywords()));
        tailored.setExperience(rankAndRewriteExperience(tailored.getExperience(), analysis));
        tailored.setProjects(rankAndRewriteProjects(tailored.getProjects(), analysis));

        TailoringResult result = new TailoringResult();
        result.setTailoredResume(tailored);
        result.setMatchedKeywords(matched);
        result.setMissingKeywords(missing);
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

    private List<String> prioritizeSkills(List<String> skills, List<String> keywords) {
        Set<String> keywordSet = new LinkedHashSet<>(lowercaseList(keywords));
        return skills.stream()
                .sorted((a, b) -> Boolean.compare(keywordSet.contains(b.toLowerCase(Locale.ROOT)), keywordSet.contains(a.toLowerCase(Locale.ROOT))))
                .toList();
    }

    private List<Experience> rankAndRewriteExperience(List<Experience> source, JobAnalysis analysis) {
        return source.stream()
                .sorted((a, b) -> Double.compare(scoreExperience(b, analysis), scoreExperience(a, analysis)))
                .limit(4)
                .map(item -> rewriteExperience(item, analysis))
                .collect(Collectors.toList());
    }

    private double scoreExperience(Experience experience, JobAnalysis analysis) {
        String text = String.join(" ", experience.getBullets()) + " " + String.join(" ", experience.getTechnologies());
        String target = String.join(" ", analysis.getKeywords());
        return TextMatchUtil.overlapScore(text, target);
    }

    private Experience rewriteExperience(Experience experience, JobAnalysis analysis) {
        List<String> keywords = analysis.getKeywords();
        List<String> rewritten = experience.getBullets().stream()
                .map(bullet -> rewriteBullet(bullet, keywords))
                .limit(4)
                .toList();
        experience.setBullets(rewritten);
        return experience;
    }

    private List<Project> rankAndRewriteProjects(List<Project> source, JobAnalysis analysis) {
        return source.stream()
                .sorted((a, b) -> Double.compare(scoreProject(b, analysis), scoreProject(a, analysis)))
                .limit(3)
                .map(item -> rewriteProject(item, analysis))
                .collect(Collectors.toList());
    }

    private double scoreProject(Project project, JobAnalysis analysis) {
        String text = String.join(" ", project.getBullets()) + " " + project.getDescription();
        String target = String.join(" ", analysis.getKeywords());
        return TextMatchUtil.overlapScore(text, target);
    }

    private Project rewriteProject(Project project, JobAnalysis analysis) {
        List<String> rewritten = project.getBullets().stream()
                .map(bullet -> rewriteBullet(bullet, analysis.getKeywords()))
                .limit(3)
                .toList();
        project.setBullets(rewritten);
        return project;
    }

    private String rewriteBullet(String bullet, List<String> keywords) {
        String lower = bullet.toLowerCase(Locale.ROOT);
        for (String keyword : keywords) {
            if (lower.contains(keyword.toLowerCase(Locale.ROOT))) {
                return bullet;
            }
        }
        for (String keyword : keywords) {
            if (keyword.length() > 3) {
                return "Applied " + keyword + " in " + bullet;
            }
        }
        return bullet;
    }
}
