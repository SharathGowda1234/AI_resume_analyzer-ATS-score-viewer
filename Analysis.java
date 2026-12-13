package com.portfolio.resume.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Analysis {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fileName;
    private int score;
    @Column(length = 5000) private String summary;
    @Column(length = 5000) private String suggestions;
    @Column(length = 5000) private String skills;
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Analysis() {}
    public Analysis(String fileName, int score, String summary, String suggestions, String skills) {
        this.fileName=fileName; this.score=score; this.summary=summary; this.suggestions=suggestions; this.skills=skills;
    }
    public Long getId(){return id;}
    public String getFileName(){return fileName;}
    public int getScore(){return score;}
    public String getSummary(){return summary;}
    public String getSuggestions(){return suggestions;}
    public String getSkills(){return skills;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
