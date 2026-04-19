package com.example.resumetailor.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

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

            ProcessBuilder processBuilder = new ProcessBuilder(
                    "pdflatex", "-interaction=nonstopmode", "resume.tex"
            );
            processBuilder.directory(runDir.toFile());
            Process process = processBuilder.start();
            int code = process.waitFor();
            if (code != 0) {
                String logs = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
                throw new IllegalStateException("LaTeX compilation failed: " + logs);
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
}
