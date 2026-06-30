package com.example.placement.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "job_applications")
public class JobApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_id", referencedColumnName = "id")
    private Job job;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", referencedColumnName = "id")
    private Student student;

    private LocalDate appliedDate = LocalDate.now();

    private String status = "APPLIED"; // APPLIED, SHORTLISTED, SELECTED, REJECTED

    private String resumeKeywords;

    public JobApplication() {}

    public JobApplication(Job job, Student student) {
        this.job = job;
        this.student = student;
        this.appliedDate = LocalDate.now();
        this.status = "APPLIED";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public LocalDate getAppliedDate() { return appliedDate; }
    public void setAppliedDate(LocalDate appliedDate) { this.appliedDate = appliedDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getResumeKeywords() { return resumeKeywords; }
    public void setResumeKeywords(String resumeKeywords) { this.resumeKeywords = resumeKeywords; }
}
