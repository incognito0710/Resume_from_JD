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

            runPdflatex(runDir);
            runPdflatex(runDir);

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

    private void runPdflatex(Path runDir) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder(
                "pdflatex", "-interaction=nonstopmode", "-halt-on-error", "-file-line-error", "resume.tex"
        );
        processBuilder.directory(runDir.toFile());
        processBuilder.redirectErrorStream(true);
        processBuilder.environment().put("MIKTEX_NONINTERACTIVE", "1");
        Process process = processBuilder.start();

        boolean completed = process.waitFor(120, TimeUnit.SECONDS);
        if (!completed) {
            process.destroyForcibly();
            throw new IllegalStateException("LaTeX compilation timed out. MiKTeX may be waiting for package install; open MiKTeX Console and install missing packages.");
        }

        int code = process.exitValue();
        String logs = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (code != 0) {
            Files.writeString(runDir.resolve("latex-error.log"), truncate(logs, 12000), StandardCharsets.UTF_8);
            throw new IllegalStateException("LaTeX compilation failed: " + truncate(logs, 2500));
        }
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return "";
        }
        String compact = value.replace("\r", " ").replace("\n", " ").replaceAll("\\s+", " ").trim();
        if (compact.length() <= max) {
            return compact;
        }
        return compact.substring(0, max) + "...";
    }

}
