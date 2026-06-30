package com.example.placement.controller;

import com.example.placement.entity.*;
import com.example.placement.repository.StudentRepository;
import com.example.placement.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentRestController {

    private final StudentRepository studentRepository;
    private final PlacementService placementService;
    private final ResumeParserService resumeParserService;
    private final com.example.placement.repository.UserRepository userRepository;

    public StudentRestController(StudentRepository studentRepository,
                                 PlacementService placementService,
                                 ResumeParserService resumeParserService,
                                 com.example.placement.repository.UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.placementService = placementService;
        this.resumeParserService = resumeParserService;
        this.userRepository = userRepository;
    }

    private Student getLoggedInStudent() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Not authenticated");
        }
        String username = auth.getName();
        return studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Student profile not found for user: " + username));
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        try {
            return ResponseEntity.ok(getLoggedInStudent());
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, Object> body) {
        try {
            Student student = getLoggedInStudent();
            student.setName((String) body.get("name"));
            student.setEmail((String) body.get("email"));
            student.setPhone((String) body.get("phone"));
            student.setCgpa(Double.valueOf(body.get("cgpa").toString()));
            student.setSkills((String) body.get("skills"));
            Student saved = studentRepository.save(student);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/resume/upload")
    public ResponseEntity<?> uploadResume(@RequestParam("file") MultipartFile file) {
        try {
            Student student = getLoggedInStudent();
            if (file.isEmpty() || !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.badRequest().body(Map.of("error", "Please upload a valid PDF file."));
            }

            Path uploadDir = Paths.get("uploads");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String filename = "resume_" + student.getId() + "_" + System.currentTimeMillis() + ".pdf";
            Path filePath = uploadDir.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            student.setResumePath(filePath.toString());

            File pdfFile = filePath.toFile();
            String extractedText = resumeParserService.extractText(pdfFile);
            List<String> skillsList = resumeParserService.extractSkills(extractedText);
            
            String parsedSkills = String.join(", ", skillsList);
            student.setResumeSkills(parsedSkills);
            studentRepository.save(student);

            return ResponseEntity.ok(Map.of("success", true, "skills", skillsList, "filename", filename));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "File upload failed: " + e.getMessage()));
        }
    }

    @GetMapping("/applications")
    public ResponseEntity<?> getApplications() {
        try {
            Student student = getLoggedInStudent();
            return ResponseEntity.ok(placementService.getApplicationsForStudent(student.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/interviews")
    public ResponseEntity<?> getInterviews() {
        try {
            Student student = getLoggedInStudent();
            return ResponseEntity.ok(placementService.getInterviewsForStudent(student.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/apply")
    public ResponseEntity<?> applyForJob(@RequestBody Map<String, Long> body) {
        try {
            Student student = getLoggedInStudent();
            if (student.getResumePath() == null || student.getResumePath().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Please upload your resume in the 'My Profile' tab before applying for jobs."));
            }
            Long jobId = body.get("jobId");
            JobApplication app = placementService.applyForJob(student.getId(), jobId);
            return ResponseEntity.ok(app);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body) {
        try {
            Student student = getLoggedInStudent();
            AppUser user = student.getUser();
            String oldPassword = body.get("oldPassword");
            String newPassword = body.get("newPassword");

            org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
            if (!encoder.matches(oldPassword, user.getPassword())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Incorrect old password."));
            }

            user.setPassword(encoder.encode(newPassword));
            userRepository.save(user);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
