package com.example.resumetailor.service;

import com.example.resumetailor.model.JobAnalysis;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class JobAnalyzerService {

    private static final List<String> SKILL_DICTIONARY = List.of(
            "java", "spring boot", "microservices", "rest", "sql", "mysql", "postgresql",
            "mongodb", "aws", "docker", "kubernetes", "react", "node.js", "python",
            "redis", "kafka", "git", "ci/cd", "junit", "hibernate"
    );

    public JobAnalysis analyze(String jobDescription) {
        String text = normalize(jobDescription);
        JobAnalysis analysis = new JobAnalysis();

        analysis.setRequiredSkills(extractSkills(text));
        analysis.setKeywords(extractKeywords(text));
        analysis.setResponsibilities(extractResponsibilities(jobDescription));
        return analysis;
    }

    private String normalize(String input) {
        return input == null ? "" : input.toLowerCase(Locale.ROOT);
    }

    private List<String> extractSkills(String text) {
        List<String> skills = new ArrayList<>();
        for (String skill : SKILL_DICTIONARY) {
            if (text.contains(skill)) {
                skills.add(skill);
            }
        }
        return skills;
    }

    private List<String> extractKeywords(String text) {
        Set<String> stopWords = new LinkedHashSet<>(Arrays.asList(
                "the", "and", "for", "with", "you", "your", "are", "our", "this", "that",
                "will", "from", "have", "has", "in", "on", "to", "of", "a", "an", "as"
        ));

        Pattern pattern = Pattern.compile("\\b[a-z][a-z0-9+.#/-]{2,}\\b");
        Matcher matcher = pattern.matcher(text);
        Set<String> keywords = new LinkedHashSet<>();
        while (matcher.find() && keywords.size() < 25) {
            String token = matcher.group();
            if (!stopWords.contains(token)) {
                keywords.add(token);
            }
        }
        return new ArrayList<>(keywords);
    }

    private List<String> extractResponsibilities(String originalText) {
        if (originalText == null || originalText.isBlank()) {
            return List.of();
        }
        return Arrays.stream(originalText.split("\\r?\\n"))
                .map(String::trim)
                .filter(line -> line.startsWith("-") || line.startsWith("*") || line.matches("^\\d+\\..*"))
                .map(line -> line.replaceFirst("^[-*]\\s*", "").replaceFirst("^\\d+\\.\\s*", ""))
                .filter(line -> !line.isBlank())
                .limit(10)
                .toList();
    }
}
