package com.portfolio.resume.service;

import com.portfolio.resume.model.Analysis;
import com.portfolio.resume.repository.AnalysisRepository;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class ResumeAnalysisService {
    private static final List<String> SKILLS = List.of(
        "java","python","javascript","typescript","react","spring boot","sql","mysql",
        "machine learning","deep learning","tensorflow","pytorch","html","css","git",
        "docker","aws","rest api","fastapi","pandas","numpy","communication"
    );
    private final AnalysisRepository repository;
    public ResumeAnalysisService(AnalysisRepository repository) { this.repository = repository; }

    public Analysis analyze(String fileName, String resume, String jobDescription) {
        String text = resume.toLowerCase(Locale.ROOT);
        List<String> found = SKILLS.stream().filter(s -> text.contains(s)).toList();
        List<String> suggestions = new ArrayList<>();
        String[] sections = {"education","experience","projects","skills"};
        int sectionCount = 0;
        for (String section : sections) {
            if (text.contains(section)) sectionCount++;
            else suggestions.add("Consider adding a clearly labelled " + section + " section.");
        }
        if (resume.length() < 700) suggestions.add("Your resume appears short. Add measurable project or experience details where relevant.");
        if (!Pattern.compile("\\b(achieved|improved|built|developed|reduced|increased|implemented)\\b", Pattern.CASE_INSENSITIVE).matcher(resume).find())
            suggestions.add("Use action verbs and quantify outcomes where you can support them.");
        int score = Math.min(100, 35 + sectionCount * 10 + Math.min(found.size(), 8) * 4 + (resume.length() > 1200 ? 8 : 0));
        String match = "";
        if (jobDescription != null && !jobDescription.isBlank()) {
            String jd = jobDescription.toLowerCase(Locale.ROOT);
            List<String> matched = found.stream().filter(jd::contains).toList();
            match = "Job description keyword overlap: " + matched.size() + " of " +
                Math.max(1, SKILLS.stream().filter(jd::contains).count()) + ". Matched: " +
                (matched.isEmpty() ? "none detected" : String.join(", ", matched)) + ".";
            if (matched.isEmpty()) suggestions.add("Compare your experience with the job description and include relevant skills only when accurate.");
        }
        if (suggestions.isEmpty()) suggestions.add("Your resume contains the main expected sections. Review formatting and tailor it to each role.");
        String summary = "Detected " + found.size() + " skills and " + sectionCount + "/4 common resume sections." +
            (match.isBlank() ? "" : " " + match);
        return repository.save(new Analysis(fileName, score, summary, String.join("\n", suggestions), String.join(", ", found)));
    }
}
