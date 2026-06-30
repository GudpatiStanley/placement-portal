package com.example.placement.repository;

import com.example.placement.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationStudentId(Long studentId);
    List<Interview> findByApplicationJobCompanyId(Long companyId);
}
