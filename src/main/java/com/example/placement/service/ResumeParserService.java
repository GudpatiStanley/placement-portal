package com.example.placement.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ResumeParserService {

    private static final Set<String> TECHNICAL_DICTIONARY = Set.of(
            "java", "spring", "hibernate", "python", "javascript", "typescript", "react",
            "angular", "vue", "sql", "mysql", "postgresql", "mongodb", "aws", "docker",
            "kubernetes", "html", "css", "git", "c++", "c#", "kotlin", "swift", "excel",
            "machine learning", "deep learning", "bootstrap"
    );

    public String extractText(File file) {
        try (PDDocument document = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException e) {
            System.err.println("Failed to extract text from PDF: " + e.getMessage());
            return "";
        }
    }

    public List<String> extractSkills(String text) {
        List<String> foundSkills = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return foundSkills;
        }
        String normalized = text.toLowerCase();
        for (String skill : TECHNICAL_DICTIONARY) {
            if (normalized.contains(skill)) {
                foundSkills.add(prettify(skill));
            }
        }
        return foundSkills;
    }

    private String prettify(String raw) {
        switch (raw) {
            case "java": return "Java";
            case "spring": return "Spring Boot";
            case "hibernate": return "Hibernate";
            case "python": return "Python";
            case "javascript": return "JavaScript";
            case "typescript": return "TypeScript";
            case "react": return "React";
            case "angular": return "Angular";
            case "vue": return "Vue.js";
            case "sql": return "SQL";
            case "mysql": return "MySQL";
            case "postgresql": return "PostgreSQL";
            case "mongodb": return "MongoDB";
            case "aws": return "AWS";
            case "docker": return "Docker";
            case "kubernetes": return "Kubernetes";
            case "html": return "HTML";
            case "css": return "CSS";
            case "git": return "Git";
            case "c++": return "C++";
            case "c#": return "C#";
            case "kotlin": return "Kotlin";
            case "swift": return "Swift";
            case "excel": return "Excel";
            case "machine learning": return "Machine Learning";
            case "deep learning": return "Deep Learning";
            case "bootstrap": return "Bootstrap";
            default: return raw;
        }
    }
}
