package com.example.placement.controller;

import com.example.placement.entity.JobApplication;
import com.example.placement.entity.Student;
import com.example.placement.entity.Company;
import com.example.placement.entity.Interview;
import com.example.placement.repository.StudentRepository;
import com.example.placement.repository.CompanyRepository;
import com.example.placement.repository.JobApplicationRepository;
import com.example.placement.repository.InterviewRepository;
import com.example.placement.service.PlacementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {

    private final PlacementService placementService;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final InterviewRepository interviewRepository;

    public AdminRestController(PlacementService placementService,
                               StudentRepository studentRepository,
                               CompanyRepository companyRepository,
                               JobApplicationRepository jobApplicationRepository,
                               InterviewRepository interviewRepository) {
        this.placementService = placementService;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.interviewRepository = interviewRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(placementService.getPlacementStatistics());
    }

    @GetMapping("/students")
    public ResponseEntity<?> getStudents(
            @RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "placed", required = false) Boolean placed,
            @RequestParam(value = "minCgpa", required = false) Double minCgpa,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Student> students = studentRepository.searchStudents(query, placed, minCgpa, pageable);
        return ResponseEntity.ok(students);
    }

    @GetMapping("/companies")
    public ResponseEntity<List<Company>> getCompanies() {
        return ResponseEntity.ok(companyRepository.findAll());
    }

    @GetMapping("/applications")
    public ResponseEntity<List<JobApplication>> getApplications() {
        return ResponseEntity.ok(jobApplicationRepository.findAll());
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

    @GetMapping("/report")
    public ResponseEntity<byte[]> getReport() {
        List<Student> students = studentRepository.findAll();
        StringBuilder csv = new StringBuilder();
        csv.append("Student ID,Name,Email,Phone,CGPA,Skills,Placement Status\n");

        for (Student s : students) {
            csv.append(s.getId()).append(",")
                    .append("\"").append(s.getName().replace("\"", "\"\"")).append("\",")
                    .append(s.getEmail()).append(",")
                    .append(s.getPhone()).append(",")
                    .append(s.getCgpa()).append(",")
                    .append("\"").append(s.getSkills() != null ? s.getSkills().replace("\"", "\"\"") : "").append("\",")
                    .append(s.isPlaced() ? "Placed" : "Unplaced").append("\n");
        }

        byte[] data = csv.toString().getBytes();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDispositionFormData("attachment", "placement-report.csv");
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }
}
