package com.example.placement.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @JsonIgnore
    private AppUser user;

    private String name;
    private String email;
    private String phone;
    private Double cgpa;

    @Column(length = 1000)
    private String skills;

    private String resumePath;

    @Column(length = 1000)
    private String resumeSkills;

    private boolean placed = false;

    public Student() {}

    public Student(AppUser user, String name, String email, String phone, Double cgpa, String skills) {
        this.user = user;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.cgpa = cgpa;
        this.skills = skills;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Double getCgpa() { return cgpa; }
    public void setCgpa(Double cgpa) { this.cgpa = cgpa; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getResumePath() { return resumePath; }
    public void setResumePath(String resumePath) { this.resumePath = resumePath; }

    public String getResumeSkills() { return resumeSkills; }
    public void setResumeSkills(String resumeSkills) { this.resumeSkills = resumeSkills; }

    public boolean isPlaced() { return placed; }
    public void setPlaced(boolean placed) { this.placed = placed; }
}
