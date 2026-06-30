package com.example.placement.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "jobs")
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id", referencedColumnName = "id")
    private Company company;

    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 1000)
    private String requirements; // comma-separated skills, e.g. "Java, SQL"

    private Double salaryPackage; // in LPA, e.g., 8.5
    private String location;
    private LocalDate postedDate = LocalDate.now();
    private LocalDate expiryDate;
    private boolean active = true;

    public Job() {}

    public Job(Company company, String title, String description, String requirements, Double salaryPackage, String location) {
        this.company = company;
        this.title = title;
        this.description = description;
        this.requirements = requirements;
        this.salaryPackage = salaryPackage;
        this.location = location;
        this.postedDate = LocalDate.now();
        this.expiryDate = LocalDate.now().plusDays(30);
        this.active = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }

    public Double getSalaryPackage() { return salaryPackage; }
    public void setSalaryPackage(Double salaryPackage) { this.salaryPackage = salaryPackage; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDate getPostedDate() { return postedDate; }
    public void setPostedDate(LocalDate postedDate) { this.postedDate = postedDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
