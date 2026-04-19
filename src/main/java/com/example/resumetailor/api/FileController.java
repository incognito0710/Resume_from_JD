package com.example.resumetailor.api;

import com.example.resumetailor.config.AppProperties;
import com.example.resumetailor.service.FileTokenService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/files")
public class FileController {

    private final AppProperties appProperties;
    private final FileTokenService fileTokenService;

    public FileController(AppProperties appProperties, FileTokenService fileTokenService) {
        this.appProperties = appProperties;
        this.fileTokenService = fileTokenService;
    }

    @GetMapping("/{token}/resume.pdf")
    public ResponseEntity<Resource> downloadPdf(@PathVariable String token) {
        String outputId = fileTokenService.parseOutputId(token);
        Path file = Path.of(appProperties.getOutputDir()).resolve(outputId).resolve("resume.pdf").normalize();
        return serveFile(file, MediaType.APPLICATION_PDF, "resume.pdf");
    }

    @GetMapping("/{token}/resume.tex")
    public ResponseEntity<Resource> downloadTex(@PathVariable String token) {
        String outputId = fileTokenService.parseOutputId(token);
        Path file = Path.of(appProperties.getOutputDir()).resolve(outputId).resolve("resume.tex").normalize();
        return serveFile(file, MediaType.TEXT_PLAIN, "resume.tex");
    }

    private ResponseEntity<Resource> serveFile(Path file, MediaType mediaType, String filename) {
        try {
            if (!Files.exists(file)) {
                return ResponseEntity.notFound().build();
            }
            Resource resource = new FileSystemResource(file);
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
