package com.example.placement.service;

import com.example.placement.entity.AppUser;
import com.example.placement.entity.Role;
import com.example.placement.entity.Student;
import com.example.placement.entity.Company;
import com.example.placement.repository.UserRepository;
import com.example.placement.repository.StudentRepository;
import com.example.placement.repository.CompanyRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository, StudentRepository studentRepository, CompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
    }

    public Optional<AppUser> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Transactional
    public AppUser register(String username, String rawPassword, Role role, String securityQuestion, String securityAnswer) {
        String encoded = passwordEncoder.encode(rawPassword);
        AppUser u = new AppUser(username, encoded, role);
        u.setSecurityQuestion(securityQuestion);
        u.setSecurityAnswer(securityAnswer != null ? securityAnswer.toLowerCase().trim() : null);
        return userRepository.save(u);
    }

    @Transactional
    public AppUser register(String username, String rawPassword, Role role) {
        return register(username, rawPassword, role, null, null);
    }

    @Transactional
    public Student registerStudent(String username, String rawPassword, String name, String email, String phone, Double cgpa, String skills, String securityQuestion, String securityAnswer) {
        AppUser user = register(username, rawPassword, Role.ROLE_STUDENT, securityQuestion, securityAnswer);
        Student student = new Student(user, name, email, phone, cgpa, skills);
        return studentRepository.save(student);
    }

    @Transactional
    public Company registerCompany(String username, String rawPassword, String name, String email, String website, String description, String securityQuestion, String securityAnswer) {
        AppUser user = register(username, rawPassword, Role.ROLE_COMPANY, securityQuestion, securityAnswer);
        Company company = new Company(user, name, email, website, description);
        return companyRepository.save(company);
    }
}

