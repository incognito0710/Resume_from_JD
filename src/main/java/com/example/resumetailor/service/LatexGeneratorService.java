package com.example.resumetailor.service;

import com.example.resumetailor.model.Education;
import com.example.resumetailor.model.Experience;
import com.example.resumetailor.model.Project;
import com.example.resumetailor.model.Resume;
import org.springframework.stereotype.Service;

@Service
public class LatexGeneratorService {

    public String generate(Resume resume) {
        StringBuilder sb = new StringBuilder();
        sb.append("\\documentclass[11pt]{article}\n");
        sb.append("\\usepackage[margin=0.65in]{geometry}\n");
        sb.append("\\usepackage[hidelinks]{hyperref}\n");
        sb.append("\\usepackage{enumitem}\n");
        sb.append("\\setlist[itemize]{leftmargin=*, itemsep=2pt, topsep=2pt}\n");
        sb.append("\\pagestyle{empty}\n");
        sb.append("\\begin{document}\n");

        sb.append("\\begin{center}\n");
        sb.append("{\\LARGE \\textbf{").append(escape(resume.getName())).append("}}\\\\\n");
        sb.append(escape(nullSafe(resume.getEmail())));
        if (notBlank(resume.getPhone())) {
            sb.append(" \\quad ").append(escape(resume.getPhone()));
        }
        if (notBlank(resume.getLocation())) {
            sb.append(" \\quad ").append(escape(resume.getLocation()));
        }
        sb.append("\n\\end{center}\n");

        section(sb, "Summary");
        sb.append(escape(nullSafe(resume.getSummary()))).append("\n");

        section(sb, "Skills");
        sb.append(escape(String.join(" | ", resume.getSkills()))).append("\n");

        section(sb, "Experience");
        for (Experience exp : resume.getExperience()) {
            sb.append("\\textbf{").append(escape(nullSafe(exp.getTitle()))).append("}");
            if (notBlank(exp.getCompany())) {
                sb.append(" -- ").append(escape(exp.getCompany()));
            }
            if (notBlank(exp.getDuration())) {
                sb.append(" \\hfill ").append(escape(exp.getDuration()));
            }
            sb.append("\\\\\n");
            sb.append("\\begin{itemize}\n");
            exp.getBullets().forEach(b -> sb.append("\\item ").append(escape(b)).append("\n"));
            sb.append("\\end{itemize}\n");
        }

        section(sb, "Projects");
        for (Project project : resume.getProjects()) {
            sb.append("\\textbf{").append(escape(nullSafe(project.getName()))).append("}\\\\\n");
            if (notBlank(project.getDescription())) {
                sb.append(escape(project.getDescription())).append("\\\\\n");
            }
            sb.append("\\begin{itemize}\n");
            project.getBullets().forEach(b -> sb.append("\\item ").append(escape(b)).append("\n"));
            sb.append("\\end{itemize}\n");
        }

        section(sb, "Education");
        for (Education edu : resume.getEducation()) {
            sb.append("\\textbf{").append(escape(nullSafe(edu.getDegree()))).append("}");
            if (notBlank(edu.getInstitution())) {
                sb.append(" -- ").append(escape(edu.getInstitution()));
            }
            if (notBlank(edu.getYear())) {
                sb.append(" \\hfill ").append(escape(edu.getYear()));
            }
            sb.append("\\\\\n");
        }

        sb.append("\\end{document}\n");
        return sb.toString();
    }

    private void section(StringBuilder sb, String title) {
        sb.append("\\vspace{6pt}\\noindent\\textbf{\\large ").append(title).append("}\\\\\n");
        sb.append("\\hrule\\vspace{4pt}\n");
    }

    private String escape(String input) {
        if (input == null) {
            return "";
        }
        String normalized = input
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .replace('\u00A0', ' ')
                .replace('\u2022', '-')
                .replace('\u2013', '-')
                .replace('\u2014', '-')
                .replace('\u2018', '\'')
                .replace('\u2019', '\'')
                .replace('\u201C', '"')
                .replace('\u201D', '"')
                .replace('\u2026', '.');

        normalized = normalized
                .chars()
                .map(ch -> ch >= 32 && ch <= 126 || ch == '\n' || ch == '\t' ? ch : ' ')
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();

        return normalized
                .replace("\\", "\\textbackslash{}")
                .replace("&", "\\&")
                .replace("%", "\\%")
                .replace("$", "\\$")
                .replace("#", "\\#")
                .replace("_", "\\_")
                .replace("{", "\\{")
                .replace("}", "\\}")
                .replace("~", "\\textasciitilde{}")
                .replace("^", "\\textasciicircum{}")
                .replace("\n", " ");
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }
}
