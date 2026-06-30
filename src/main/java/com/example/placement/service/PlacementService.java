package com.example.placement.service;

import com.example.placement.entity.*;
import com.example.placement.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PlacementService {

    private final JobRepository jobRepository;
    private final StudentRepository studentRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final InterviewRepository interviewRepository;
    private final EmailService emailService;

    public PlacementService(JobRepository jobRepository,
                            StudentRepository studentRepository,
                            JobApplicationRepository jobApplicationRepository,
                            InterviewRepository interviewRepository,
                            EmailService emailService) {
        this.jobRepository = jobRepository;
        this.studentRepository = studentRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.interviewRepository = interviewRepository;
        this.emailService = emailService;
    }

    // --- Job Methods ---
    public Job postJob(Long companyId, String title, String description, String requirements, Double salaryPackage, String location, java.time.LocalDate expiryDate, CompanyRepository companyRepository) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Company not found"));
        Job job = new Job(company, title, description, requirements, salaryPackage, location);
        if (expiryDate != null) {
            job.setExpiryDate(expiryDate);
        }
        return jobRepository.save(job);
    }

    public Page<Job> getJobs(String query, Double minSalary, Pageable pageable) {
        return jobRepository.searchActiveJobs(query, minSalary, pageable);
    }

    public List<Job> getJobsByCompany(Long companyId) {
        return jobRepository.findByCompanyId(companyId);
    }

    public List<Job> getJobsByCompanyAndActive(Long companyId, boolean active) {
        return jobRepository.findByCompanyIdAndActive(companyId, active);
    }

    public Optional<Job> getJobById(Long jobId) {
        return jobRepository.findById(jobId);
    }

    // --- Application Methods ---
    @Transactional
    public JobApplication applyForJob(Long studentId, Long jobId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        if (jobApplicationRepository.existsByJobIdAndStudentId(jobId, studentId)) {
            throw new IllegalStateException("You have already applied for this job.");
        }

        JobApplication application = new JobApplication(job, student);
        
        // Match skills between resume and job requirements
        if (student.getResumeSkills() != null && !student.getResumeSkills().isBlank()) {
            String[] reqs = job.getRequirements().split(",");
            String resumeLower = student.getResumeSkills().toLowerCase();
            StringBuilder matched = new StringBuilder();
            for (String req : reqs) {
                String cleanReq = req.trim().toLowerCase();
                if (!cleanReq.isEmpty() && resumeLower.contains(cleanReq)) {
                    if (matched.length() > 0) matched.append(", ");
                    matched.append(req.trim());
                }
            }
            application.setResumeKeywords(matched.toString());
        }

        JobApplication saved = jobApplicationRepository.save(application);

        // Notify Company
        emailService.sendEmail(
                job.getCompany().getEmail(),
                "New Applicant: " + student.getName() + " - " + job.getTitle(),
                "Hello " + job.getCompany().getName() + ",\n\n" +
                        student.getName() + " has applied for your job opening: " + job.getTitle() + ".\n" +
                        "CGPA: " + student.getCgpa() + "\n" +
                        "Skills Match: " + (application.getResumeKeywords() != null ? application.getResumeKeywords() : "N/A") + "\n\n" +
                        "Please log in to your dashboard to review this application.\n\nBest regards,\nPlacement Portal"
        );

        return saved;
    }

    public List<JobApplication> getApplicationsForStudent(Long studentId) {
        return jobApplicationRepository.findByStudentId(studentId);
    }

    public List<JobApplication> getApplicationsForCompany(Long companyId) {
        return jobApplicationRepository.findByJobCompanyId(companyId);
    }

    @Transactional
    public JobApplication updateApplicationStatus(Long applicationId, String status) {
        JobApplication application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        application.setStatus(status);
        
        // If student is SELECTED, update their placement status
        if ("SELECTED".equalsIgnoreCase(status)) {
            Student student = application.getStudent();
            student.setPlaced(true);
            studentRepository.save(student);
        }

        JobApplication saved = jobApplicationRepository.save(application);

        // Notify Student
        emailService.sendEmail(
                application.getStudent().getEmail(),
                "Job Application Status Update: " + application.getJob().getTitle(),
                "Hello " + application.getStudent().getName() + ",\n\n" +
                        "Your application status for " + application.getJob().getTitle() + " at " +
                        application.getJob().getCompany().getName() + " has been updated to: " + status + ".\n\n" +
                        "Please check your portal dashboard for further details.\n\nBest regards,\nPlacement Portal"
        );

        return saved;
    }

    // --- Interview Methods ---
    @Transactional
    public Interview scheduleInterview(Long applicationId, LocalDateTime dateTime, String location) {
        JobApplication application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        Interview interview = new Interview(application, dateTime, location);
        Interview saved = interviewRepository.save(interview);

        // Update application status to SHORTLISTED automatically when interview is scheduled
        application.setStatus("SHORTLISTED");
        jobApplicationRepository.save(application);

        // Send Email to Student
        emailService.sendEmail(
                application.getStudent().getEmail(),
                "Interview Scheduled: " + application.getJob().getTitle(),
                "Hello " + application.getStudent().getName() + ",\n\n" +
                        "You have been shortlisted for an interview with " + application.getJob().getCompany().getName() +
                        " for the role of " + application.getJob().getTitle() + ".\n\n" +
                        "Date & Time: " + dateTime + "\n" +
                        "Location/Link: " + location + "\n\n" +
                        "Please prepare well and join on time.\n\nBest regards,\nPlacement Portal"
        );

        // Send Email to Company
        emailService.sendEmail(
                application.getJob().getCompany().getEmail(),
                "Interview Scheduled Confirmation: " + application.getJob().getTitle(),
                "Hello " + application.getJob().getCompany().getName() + ",\n\n" +
                        "An interview has been scheduled for " + application.getStudent().getName() +
                        " for the position of " + application.getJob().getTitle() + ".\n\n" +
                        "Date & Time: " + dateTime + "\n" +
                        "Location/Link: " + location + "\n\n" +
                        "Best regards,\nPlacement Portal"
        );

        return saved;
    }

    public List<Interview> getInterviewsForStudent(Long studentId) {
        return interviewRepository.findByApplicationStudentId(studentId);
    }

    public List<Interview> getInterviewsForCompany(Long companyId) {
        return interviewRepository.findByApplicationJobCompanyId(companyId);
    }

    // --- Reporting & Stats ---
    public Map<String, Object> getPlacementStatistics() {
        long totalStudents = studentRepository.count();
        long placedStudents = studentRepository.findAll().stream().filter(Student::isPlaced).count();
        long totalCompanies = jobRepository.findAll().stream().map(j -> j.getCompany().getId()).distinct().count();
        long totalJobs = jobRepository.count();
        long totalApplications = jobApplicationRepository.count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", totalStudents);
        stats.put("placedStudents", placedStudents);
        stats.put("unplacedStudents", totalStudents - placedStudents);
        stats.put("placementPercentage", totalStudents > 0 ? ((double) placedStudents / totalStudents) * 100 : 0.0);
        stats.put("totalCompanies", totalCompanies);
        stats.put("totalJobs", totalJobs);
        stats.put("totalApplications", totalApplications);

        return stats;
    }
}
