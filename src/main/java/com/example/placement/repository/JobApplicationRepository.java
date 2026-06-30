package com.example.placement.repository;

import com.example.placement.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByStudentId(Long studentId);
    List<JobApplication> findByJobCompanyId(Long companyId);
    List<JobApplication> findByJobId(Long jobId);
    boolean existsByJobIdAndStudentId(Long jobId, Long studentId);
}
