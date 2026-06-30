package com.example.placement.repository;

import com.example.placement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByUserUsername(String username);

    @Query("SELECT s FROM Student s WHERE " +
           "(:query IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(s.skills) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:placed IS NULL OR s.placed = :placed) AND " +
           "(:minCgpa IS NULL OR s.cgpa >= :minCgpa)")
    Page<Student> searchStudents(
            @Param("query") String query,
            @Param("placed") Boolean placed,
            @Param("minCgpa") Double minCgpa,
            Pageable pageable
    );

    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
}
