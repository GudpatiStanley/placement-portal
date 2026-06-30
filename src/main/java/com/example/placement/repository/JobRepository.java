package com.example.placement.repository;

import com.example.placement.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByCompanyId(Long companyId);
    List<Job> findByCompanyIdAndActive(Long companyId, boolean active);
    List<Job> findByActiveTrue();

    @Query("SELECT j FROM Job j WHERE j.active = true AND " +
           "(:query IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(j.location) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(j.company.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(j.requirements) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:minSalary IS NULL OR j.salaryPackage >= :minSalary)")
    Page<Job> searchActiveJobs(
            @Param("query") String query,
            @Param("minSalary") Double minSalary,
            Pageable pageable
    );

    @Query("SELECT j FROM Job j WHERE " +
           "(:query IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(j.location) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(j.company.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(j.requirements) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:minSalary IS NULL OR j.salaryPackage >= :minSalary)")
    Page<Job> searchJobs(
            @Param("query") String query,
            @Param("minSalary") Double minSalary,
            Pageable pageable
    );
}
