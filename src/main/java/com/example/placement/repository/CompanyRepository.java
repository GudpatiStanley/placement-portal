package com.example.placement.repository;

import com.example.placement.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByUserId(Long userId);
    Optional<Company> findByUserUsername(String username);
    boolean existsByEmail(String email);
}
