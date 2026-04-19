package com.example.resumetailor.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class PdfBuilderService {

    public String resolveOutputId(Path pdfPath) {
        Path parent = pdfPath.getParent();
        if (parent == null) {
            throw new IllegalStateException("Invalid PDF path");
        }
        return parent.getFileName().toString();
    }

    public Path compileLatexToPdf(String latexSource, Path outputRoot) {
        try {
            Path runDir = Files.createDirectories(outputRoot.resolve(UUID.randomUUID().toString()));
            Path texFile = runDir.resolve("resume.tex");
            Files.writeString(texFile, latexSource, StandardCharsets.UTF_8);

            ProcessBuilder processBuilder = buildProcessBuilder(runDir);
            processBuilder.directory(runDir.toFile());
            Process process = processBuilder.start();
            boolean completed = process.waitFor(45, TimeUnit.SECONDS);
            if (!completed) {
                process.destroyForcibly();
                throw new IllegalStateException("LaTeX compilation timed out");
            }
            int code = process.exitValue();
            if (code != 0) {
                String stdout = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
                String logs = (stdout + "\n" + stderr).trim();
                throw new IllegalStateException("LaTeX compilation failed: " + truncate(logs, 2500));
            }

            Path pdfFile = runDir.resolve("resume.pdf");
            if (!Files.exists(pdfFile)) {
                throw new IllegalStateException("PDF file was not generated");
            }
            return pdfFile;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to execute LaTeX compiler: " + ex.getMessage(), ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Compilation interrupted", ex);
        }
    }

    private ProcessBuilder buildProcessBuilder(Path runDir) {
        ProcessBuilder latexmk = new ProcessBuilder(
                "latexmk", "-pdf", "-interaction=nonstopmode", "resume.tex"
        );
        latexmk.directory(runDir.toFile());
        try {
            Process probe = new ProcessBuilder("latexmk", "-v").start();
            boolean ok = probe.waitFor(5, TimeUnit.SECONDS) && probe.exitValue() == 0;
            if (ok) {
                return latexmk;
            }
        } catch (Exception ignored) {
        }
        return new ProcessBuilder("pdflatex", "-interaction=nonstopmode", "resume.tex");
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return "";
        }
        if (value.length() <= max) {
            return value;
        }
        return value.substring(0, max) + "...";
    }
}
