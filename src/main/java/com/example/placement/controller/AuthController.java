package com.example.placement.controller;

import com.example.placement.entity.AppUser;
import com.example.placement.entity.Role;
import com.example.placement.security.JwtUtil;
import com.example.placement.service.UserService;
import com.example.placement.repository.StudentRepository;
import com.example.placement.repository.CompanyRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final com.example.placement.repository.UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserService userService, JwtUtil jwtUtil, StudentRepository studentRepository, CompanyRepository companyRepository, com.example.placement.repository.UserRepository userRepository) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/register/student")
    public ResponseEntity<?> registerStudent(@RequestBody Map<String, Object> body) {
        try {
            String username = (String) body.get("username");
            String password = (String) body.get("password");
            String name = (String) body.get("name");
            String email = (String) body.get("email");
            String phone = (String) body.get("phone");
            Double cgpa = Double.valueOf(body.get("cgpa").toString());
            String skills = (String) body.get("skills");
            String securityQuestion = (String) body.get("securityQuestion");
            String securityAnswer = (String) body.get("securityAnswer");

            var opt = userService.findByUsername(username);
            if (opt.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Username already exists"));
            }
            if (studentRepository.existsByEmail(email)) {
                return ResponseEntity.badRequest().body(Map.of("error", "An account with this email already exists."));
            }
            if (studentRepository.existsByPhone(phone)) {
                return ResponseEntity.badRequest().body(Map.of("error", "An account with this phone number already exists."));
            }

            var student = userService.registerStudent(username, password, name, email, phone, cgpa, skills, securityQuestion, securityAnswer);
            return ResponseEntity.ok(Map.of("success", true, "studentId", student.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/register/company")
    public ResponseEntity<?> registerCompany(@RequestBody Map<String, Object> body) {
        try {
            String username = (String) body.get("username");
            String password = (String) body.get("password");
            String name = (String) body.get("name");
            String email = (String) body.get("email");
            String website = (String) body.get("website");
            String description = (String) body.get("description");
            String securityQuestion = (String) body.get("securityQuestion");
            String securityAnswer = (String) body.get("securityAnswer");

            var opt = userService.findByUsername(username);
            if (opt.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Username already exists"));
            }
            if (companyRepository.existsByEmail(email)) {
                return ResponseEntity.badRequest().body(Map.of("error", "An account with this email already exists."));
            }

            var company = userService.registerCompany(username, password, name, email, website, description, securityQuestion, securityAnswer);
            return ResponseEntity.ok(Map.of("success", true, "companyId", company.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String intendedRole = body.get("intendedRole");
        
        var opt = userService.findByUsername(username);
        if (opt.isPresent()) {
            var u = opt.get();
            if (passwordEncoder.matches(password, u.getPassword())) {
                if (intendedRole != null && !intendedRole.isBlank()) {
                    if (!u.getRole().name().equalsIgnoreCase(intendedRole)) {
                        return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
                    }
                }
                
                String token = jwtUtil.generateToken(username);
                Map<String, Object> resp = new HashMap<>();
                resp.put("token", token);
                resp.put("username", u.getUsername());
                resp.put("role", u.getRole().name());
                resp.put("userId", u.getId());

                if (u.getRole() == Role.ROLE_STUDENT) {
                    studentRepository.findByUserId(u.getId()).ifPresent(s -> resp.put("studentId", s.getId()));
                } else if (u.getRole() == Role.ROLE_COMPANY) {
                    companyRepository.findByUserId(u.getId()).ifPresent(c -> resp.put("companyId", c.getId()));
                }
                return ResponseEntity.ok(resp);
            }
        }
        return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
    }

    @GetMapping("/forgot-password/question")
    public ResponseEntity<?> getChallengeQuestion(@RequestParam("username") String username) {
        var opt = userRepository.findByUsername(username);
        if (opt.isPresent()) {
            AppUser u = opt.get();
            if (u.getSecurityQuestion() != null && !u.getSecurityQuestion().isBlank()) {
                return ResponseEntity.ok(Map.of("question", u.getSecurityQuestion()));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "No security challenge question set for this account."));
            }
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Username not found."));
    }

    @PostMapping("/forgot-password/reset")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String securityAnswer = body.get("securityAnswer");
        String newPassword = body.get("newPassword");

        if (username == null || securityAnswer == null || newPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing required fields."));
        }

        var opt = userRepository.findByUsername(username);
        if (opt.isPresent()) {
            AppUser u = opt.get();
            String storedAnswer = u.getSecurityAnswer();
            if (storedAnswer != null && storedAnswer.equalsIgnoreCase(securityAnswer.trim())) {
                u.setPassword(passwordEncoder.encode(newPassword));
                userRepository.save(u);
                return ResponseEntity.ok(Map.of("success", true, "message", "Password reset successful."));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Incorrect answer to challenge question."));
            }
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Username not found."));
    }
}

