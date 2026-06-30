package com.example.placement.controller;

import com.example.placement.entity.*;
import com.example.placement.repository.CompanyRepository;
import com.example.placement.service.PlacementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/company")
public class CompanyRestController {

    private final CompanyRepository companyRepository;
    private final PlacementService placementService;
    private final com.example.placement.repository.UserRepository userRepository;

    public CompanyRestController(CompanyRepository companyRepository, PlacementService placementService, com.example.placement.repository.UserRepository userRepository) {
        this.companyRepository = companyRepository;
        this.placementService = placementService;
        this.userRepository = userRepository;
    }

    private Company getLoggedInCompany() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Not authenticated");
        }
        String username = auth.getName();
        return companyRepository.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Company profile not found for user: " + username));
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        try {
            return ResponseEntity.ok(getLoggedInCompany());
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/jobs")
    public ResponseEntity<?> getJobs() {
        try {
            Company company = getLoggedInCompany();
            return ResponseEntity.ok(placementService.getJobsByCompany(company.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/jobs")
    public ResponseEntity<?> postJob(@RequestBody Map<String, Object> body) {
        try {
            Company company = getLoggedInCompany();
            String title = (String) body.get("title");
            String description = (String) body.get("description");
            String requirements = (String) body.get("requirements");
            Double salaryPackage = Double.valueOf(body.get("salaryPackage").toString());
            String location = (String) body.get("location");
            String expiryDateStr = (String) body.get("expiryDate");
            
            java.time.LocalDate expiryDate = null;
            if (expiryDateStr != null && !expiryDateStr.isBlank()) {
                expiryDate = java.time.LocalDate.parse(expiryDateStr);
            } else {
                expiryDate = java.time.LocalDate.now().plusDays(30);
            }

            Job job = placementService.postJob(company.getId(), title, description, requirements, salaryPackage, location, expiryDate, companyRepository);
            return ResponseEntity.ok(job);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/applicants")
    public ResponseEntity<?> getApplicants() {
        try {
            Company company = getLoggedInCompany();
            return ResponseEntity.ok(placementService.getApplicationsForCompany(company.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/applicants/status")
    public ResponseEntity<?> updateApplicantStatus(@RequestBody Map<String, Object> body) {
        try {
            Long applicationId = Long.valueOf(body.get("applicationId").toString());
            String status = (String) body.get("status");
            JobApplication app = placementService.updateApplicationStatus(applicationId, status);
            return ResponseEntity.ok(app);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/interviews")
    public ResponseEntity<?> getInterviews() {
        try {
            Company company = getLoggedInCompany();
            return ResponseEntity.ok(placementService.getInterviewsForCompany(company.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/interviews/schedule")
    public ResponseEntity<?> scheduleInterview(@RequestBody Map<String, Object> body) {
        try {
            Long applicationId = Long.valueOf(body.get("applicationId").toString());
            LocalDateTime dateTime = LocalDateTime.parse(body.get("interviewDate").toString());
            String location = body.get("location").toString();
            Interview interview = placementService.scheduleInterview(applicationId, dateTime, location);
            return ResponseEntity.ok(interview);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body) {
        try {
            Company company = getLoggedInCompany();
            AppUser user = company.getUser();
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
