package com.example.resumetailor.service;

import com.example.resumetailor.model.Education;
import com.example.resumetailor.model.Experience;
import com.example.resumetailor.model.Project;
import com.example.resumetailor.model.Resume;
import org.springframework.stereotype.Service;

@Service
public class LatexGeneratorService {

    public String generate(Resume resume, LayoutConstants constants) {
        StringBuilder sb = new StringBuilder();
        sb.append("%-------------------------\n");
        sb.append("% Resume in Latex (Jake's Resume style)\n");
        sb.append("%------------------------\n\n");
        sb.append("\\documentclass[letterpaper,").append(trimZeros(constants.getFontSizePt())).append("pt]{article}\n\n");
        sb.append("\\usepackage{latexsym}\n");
        sb.append("\\usepackage[empty]{fullpage}\n");
        sb.append("\\usepackage{titlesec}\n");
        sb.append("\\usepackage[usenames,dvipsnames]{color}\n");
        sb.append("\\usepackage{enumitem}\n");
        sb.append("\\usepackage[hidelinks]{hyperref}\n");
        sb.append("\\usepackage{fancyhdr}\n");
        sb.append("\\usepackage[english]{babel}\n");
        sb.append("\\usepackage{tabularx}\n");
        sb.append("\\IfFileExists{glyphtounicode.tex}{\\input{glyphtounicode}\\pdfgentounicode=1}{}\n\n");

        sb.append("\\pagestyle{fancy}\n");
        sb.append("\\fancyhf{}\n");
        sb.append("\\fancyfoot{}\n");
        sb.append("\\renewcommand{\\headrulewidth}{0pt}\n");
        sb.append("\\renewcommand{\\footrulewidth}{0pt}\n\n");

        sb.append("\\addtolength{\\oddsidemargin}{-").append(trimZeros(constants.getMarginLeftIn())).append("in}\n");
        sb.append("\\addtolength{\\evensidemargin}{-").append(trimZeros(constants.getMarginRightIn())).append("in}\n");
        sb.append("\\addtolength{\\textwidth}{").append(trimZeros(constants.getMarginLeftIn() + constants.getMarginRightIn())).append("in}\n");
        sb.append("\\addtolength{\\topmargin}{-").append(trimZeros(constants.getMarginTopIn())).append("in}\n");
        sb.append("\\addtolength{\\textheight}{").append(trimZeros(constants.getMarginTopIn() + constants.getMarginBottomIn())).append("in}\n\n");

        sb.append("\\urlstyle{same}\n");
        sb.append("\\raggedbottom\n");
        sb.append("\\raggedright\n");
        sb.append("\\setlength{\\tabcolsep}{0in}\n\n");

        sb.append("\\titleformat{\\section}{\\vspace{-4pt}\\scshape\\raggedright\\large}{}{0em}{}[\\color{black}\\titlerule \\vspace{-5pt}]\n\n");
        sb.append("\\newcommand{\\resumeItem}[1]{\\item\\small{{#1 \\vspace{-")
                .append(trimZeros(constants.getBulletTightenPt())).append("pt}}}}\n");
        sb.append("\\newcommand{\\resumeSubheading}[4]{\\vspace{-2pt}\\item\\begin{tabular*}{0.97\\textwidth}[t]{l@{\\extracolsep{\\fill}}r}\\textbf{#1} & #2 \\\\ \\textit{\\small#3} & \\textit{\\small #4} \\\\ \\end{tabular*}\\vspace{-7pt}}\n");
        sb.append("\\newcommand{\\resumeSubSubheading}[2]{\\item\\begin{tabular*}{0.97\\textwidth}{l@{\\extracolsep{\\fill}}r}\\textit{\\small#1} & \\textit{\\small #2} \\\\ \\end{tabular*}\\vspace{-7pt}}\n");
        sb.append("\\newcommand{\\resumeProjectHeading}[2]{\\item\\begin{tabular*}{0.97\\textwidth}{l@{\\extracolsep{\\fill}}r}\\small#1 & #2 \\\\ \\end{tabular*}\\vspace{-7pt}}\n");
        sb.append("\\newcommand{\\resumeSubItem}[1]{\\resumeItem{#1}\\vspace{-4pt}}\n");
        sb.append("\\renewcommand\\labelitemii{$\\vcenter{\\hbox{\\tiny$\\bullet$}}$}\n");
        sb.append("\\newcommand{\\resumeSubHeadingListStart}{\\begin{itemize}[leftmargin=0.15in, label={}, itemsep=")
                .append(trimZeros(constants.getItemSepPt())).append("pt, topsep=")
                .append(trimZeros(constants.getTopSepPt())).append("pt]}\n");
        sb.append("\\newcommand{\\resumeSubHeadingListEnd}{\\end{itemize}}\n");
        sb.append("\\newcommand{\\resumeItemListStart}{\\begin{itemize}[itemsep=")
                .append(trimZeros(constants.getItemSepPt())).append("pt, topsep=")
                .append(trimZeros(constants.getTopSepPt())).append("pt]}\n");
        sb.append("\\newcommand{\\resumeItemListEnd}{\\end{itemize}\\vspace{-5pt}}\n\n");

        sb.append("\\begin{document}\n");

        sb.append("%----------HEADING----------\n");
        sb.append("\\begin{center}\n");
        sb.append("\\textbf{\\Huge \\scshape ").append(escape(nullSafe(resume.getName()))).append("} \\\\ \\vspace{2pt}\n");
        sb.append("\\small ").append(escape(nullSafe(resume.getLocation())));
        if (notBlank(resume.getPhone())) {
            sb.append(" $|$ ").append(escape(resume.getPhone()));
        }
        if (notBlank(resume.getEmail())) {
            sb.append(" $|$ \\href{mailto:").append(escapeUrl(resume.getEmail())).append("}{\\underline{")
                    .append(escape(resume.getEmail())).append("}}");
        }
        sb.append("\n\\end{center}\n\n");

        sb.append("%-----------PROFESSIONAL SUMMARY-----------\n");
        sb.append("\\section{Professional Summary}\n");
        sb.append("\\small{").append(escape(nullSafe(resume.getSummary()))).append("}\n\n");

        sb.append("%-----------TECHNICAL SKILLS-----------\n");
        sb.append("\\section{Technical Skills}\n");
        sb.append("\\begin{itemize}[leftmargin=0.15in, label={}, itemsep=0pt]\n");
        sb.append("\\small{\\item{\\textbf{Skills}{: ").append(escape(String.join(", ", resume.getSkills()))).append("}}}\n");
        sb.append("\\end{itemize}\n\n");

        sb.append("%-----------EXPERIENCE-----------\n");
        sb.append("\\section{Experience}\n");
        sb.append("\\resumeSubHeadingListStart\n");
        for (Experience exp : resume.getExperience()) {
            sb.append("\\resumeSubheading{")
                    .append(escape(nullSafe(exp.getTitle())))
                    .append("}{")
                    .append(escape(nullSafe(exp.getDuration())))
                    .append("}{")
                    .append(escape(nullSafe(exp.getCompany())))
                    .append("}{}\n");
            sb.append("\\resumeItemListStart\n");
            for (String bullet : exp.getBullets()) {
                sb.append("\\resumeItem{").append(escape(bullet)).append("}\n");
            }
            sb.append("\\resumeItemListEnd\n");
        }
        sb.append("\\resumeSubHeadingListEnd\n\n");

        sb.append("%-----------PROJECTS-----------\n");
        sb.append("\\section{Projects}\n");
        sb.append("\\resumeSubHeadingListStart\n");
        for (Project project : resume.getProjects()) {
            String tech = project.getTechnologies().isEmpty() ? "" : " \\emph{" + escape(String.join(", ", project.getTechnologies())) + "}";
            sb.append("\\resumeProjectHeading{\\textbf{")
                    .append(escape(nullSafe(project.getName())))
                    .append("}")
                    .append(tech)
                    .append("}{}\n");
            sb.append("\\resumeItemListStart\n");
            if (notBlank(project.getDescription())) {
                sb.append("\\resumeItem{").append(escape(project.getDescription())).append("}\n");
            }
            for (String bullet : project.getBullets()) {
                sb.append("\\resumeItem{").append(escape(bullet)).append("}\n");
            }
            sb.append("\\resumeItemListEnd\n");
        }
        sb.append("\\resumeSubHeadingListEnd\n\n");

        sb.append("%-----------EDUCATION-----------\n");
        sb.append("\\section{Education}\n");
        sb.append("\\resumeSubHeadingListStart\n");
        for (Education edu : resume.getEducation()) {
            sb.append("\\resumeSubheading{")
                    .append(escape(nullSafe(edu.getInstitution())))
                    .append("}{")
                    .append(escape(nullSafe(edu.getYear())))
                    .append("}{")
                    .append(escape(nullSafe(edu.getDegree())))
                    .append("}{}\n");
        }
        sb.append("\\resumeSubHeadingListEnd\n\n");

        sb.append("\\end{document}\n");
        return sb.toString();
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

    private String escapeUrl(String input) {
        return input == null ? "" : input.replace(" ", "%20");
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    private String trimZeros(double value) {
        if (value == (long) value) {
            return String.format("%d", (long) value);
        }
        return String.format(java.util.Locale.ROOT, "%.2f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
}
