package com.portfolio.resume.controller;

import com.portfolio.resume.model.Analysis;
import com.portfolio.resume.repository.AnalysisRepository;
import com.portfolio.resume.service.ResumeAnalysisService;
import com.portfolio.resume.service.ResumeTextExtractor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class AnalysisController {
    private final ResumeTextExtractor extractor;
    private final ResumeAnalysisService analyzer;
    private final AnalysisRepository repository;

    public AnalysisController(ResumeTextExtractor extractor, ResumeAnalysisService analyzer, AnalysisRepository repository) {
        this.extractor=extractor; this.analyzer=analyzer; this.repository=repository;
    }

    @PostMapping(value="/analyses", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> analyze(@RequestParam("resume") MultipartFile resume,
                                     @RequestParam(value="jobDescription", required=false) String jobDescription) {
        try {
            if (resume.isEmpty()) return ResponseEntity.badRequest().body("Resume file is empty.");
            String name = resume.getOriginalFilename() == null ? "resume" : resume.getOriginalFilename();
            if (resume.getSize() > 5 * 1024 * 1024) return ResponseEntity.badRequest().body("Maximum file size is 5 MB.");
            String extracted = extractor.extract(resume);
            if (extracted.isBlank()) return ResponseEntity.badRequest().body("No readable text found. Scanned PDFs need OCR, which is not included.");
            return ResponseEntity.ok(analyzer.analyze(name, extracted, jobDescription));
        } catch (IllegalArgumentException | IOException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @GetMapping("/analyses")
    public List<Analysis> history() { return repository.findTop20ByOrderByCreatedAtDesc(); }

    @GetMapping("/health")
    public String health() { return "Resume Analyzer API is running"; }
}
