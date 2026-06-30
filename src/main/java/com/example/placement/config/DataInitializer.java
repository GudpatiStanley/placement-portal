package com.example.placement.config;

import com.example.placement.entity.*;
import com.example.placement.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DataInitializer(UserRepository userRepository,
                           AdminRepository adminRepository,
                           StudentRepository studentRepository,
                           CompanyRepository companyRepository,
                           JobRepository jobRepository) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // 0. Initialize legacy jobs active status and expiry dates
        try {
            java.util.List<Job> allJobs = jobRepository.findAll();
            boolean updatedAny = false;
            for (Job job : allJobs) {
                if (job.getExpiryDate() == null) {
                    job.setExpiryDate(java.time.LocalDate.now().plusDays(30));
                    job.setActive(true);
                    jobRepository.save(job);
                    updatedAny = true;
                }
            }
            if (updatedAny) {
                System.out.println("[Seeding] Successfully initialized active status and expiry dates for legacy job openings.");
            }
        } catch (Exception e) {
            System.err.println("[Seeding] Error updating legacy jobs: " + e.getMessage());
        }

        // 1. Ensure Default Admin exists and is set to admin/admin123
        var optAdmin = userRepository.findByUsername("admin");
        if (optAdmin.isPresent()) {
            AppUser adminUser = optAdmin.get();
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setRole(Role.ROLE_ADMIN);
            userRepository.save(adminUser);
        } else {
            AppUser adminUser = new AppUser("admin", passwordEncoder.encode("admin123"), Role.ROLE_ADMIN);
            userRepository.save(adminUser);
        }

        var optLegacyAdmin = adminRepository.findByUsername("admin");
        if (optLegacyAdmin.isPresent()) {
            Admin admin = optLegacyAdmin.get();
            admin.setPassword(passwordEncoder.encode("admin123"));
            adminRepository.save(admin);
        } else {
            Admin admin = new Admin("admin", passwordEncoder.encode("admin123"));
            adminRepository.save(admin);
        }

        // 2. Create Default Companies
        if (userRepository.findByUsername("google").isEmpty()) {
            AppUser compUser1 = new AppUser("google", passwordEncoder.encode("google123"), Role.ROLE_COMPANY);
            userRepository.save(compUser1);
            Company c1 = new Company(compUser1, "Google LLC", "careers@google.com", "https://google.com", "Search engine and cloud computing leader.");
            companyRepository.save(c1);

            // Add sample jobs
            Job j1 = new Job(c1, "Software Engineer Intern", "Exciting intern role working on Google Search infrastructure. Requirements: Java, Algorithms, Data Structures.", "Java, SQL", 18.5, "Bangalore");
            Job j2 = new Job(c1, "Associate Product Manager", "Help shape the future of products at Google. Requirements: Product Management, Agile, Communication.", "Excel", 15.0, "Hyderabad");
            jobRepository.save(j1);
            jobRepository.save(j2);
        }

        if (userRepository.findByUsername("microsoft").isEmpty()) {
            AppUser compUser2 = new AppUser("microsoft", passwordEncoder.encode("microsoft123"), Role.ROLE_COMPANY);
            userRepository.save(compUser2);
            Company c2 = new Company(compUser2, "Microsoft Corp", "recruitment@microsoft.com", "https://microsoft.com", "Empower every person and organization on the planet.");
            companyRepository.save(c2);

            Job j3 = new Job(c2, "Full Stack Web Developer", "Build cloud applications using Azure, React, and C# or TypeScript. Requirements: TypeScript, React, HTML, CSS, C#.", "TypeScript, React, HTML, CSS, C#", 22.0, "Bangalore");
            jobRepository.save(j3);
        }

        // 3. Create Default Students
        if (userRepository.findByUsername("john").isEmpty()) {
            AppUser studUser1 = new AppUser("john", passwordEncoder.encode("john123"), Role.ROLE_STUDENT);
            userRepository.save(studUser1);
            Student s1 = new Student(studUser1, "John Doe", "john.doe@college.edu", "9876543210", 9.1, "Java, Spring Boot, SQL, Git");
            studentRepository.save(s1);
        }

        if (userRepository.findByUsername("jane").isEmpty()) {
            AppUser studUser2 = new AppUser("jane", passwordEncoder.encode("jane123"), Role.ROLE_STUDENT);
            userRepository.save(studUser2);
            Student s2 = new Student(studUser2, "Jane Smith", "jane.smith@college.edu", "9123456789", 8.8, "Python, SQL, Machine Learning, Excel");
            studentRepository.save(s2);
        }

        // 4. Auto-seed 150+ companies if the table doesn't already contain seeded datasets
        if (companyRepository.count() < 10 || userRepository.findByUsername("dropbox").isEmpty()) {
            try {
                // Clear any legacy companies that do not have a linked user account (so we don't have duplicates)
                List<Company> legacyComps = companyRepository.findAll().stream()
                        .filter(c -> c.getUser() == null)
                        .collect(Collectors.toList());
                for (Company lc : legacyComps) {
                    List<Job> legacyJobs = jobRepository.findByCompanyId(lc.getId());
                    jobRepository.deleteAll(legacyJobs);
                    companyRepository.delete(lc);
                }

                ObjectMapper mapper = new ObjectMapper();
                TypeReference<List<Map<String, String>>> typeRef = new TypeReference<>() {};
                InputStream inputStream = getClass().getResourceAsStream("/companies_seed.json");
                if (inputStream != null) {
                    List<Map<String, String>> companies = mapper.readValue(inputStream, typeRef);
                    Set<String> existingNames = companyRepository.findAll().stream()
                            .map(c -> c.getName().toLowerCase())
                            .collect(Collectors.toSet());

                    for (Map<String, String> data : companies) {
                        String name = data.get("name");
                        String email = data.get("email");
                        String website = data.get("website");
                        String description = data.get("description");

                        if (!existingNames.contains(name.toLowerCase())) {
                            String cleanUsername = name.toLowerCase().replaceAll("[^a-z0-9]", "");
                            if (cleanUsername.isEmpty()) {
                                cleanUsername = "company_" + (int)(Math.random() * 100000);
                            }

                            // Ensure username is unique before creating
                            if (userRepository.findByUsername(cleanUsername).isEmpty()) {
                                AppUser compUser = new AppUser(cleanUsername, passwordEncoder.encode(cleanUsername), Role.ROLE_COMPANY);
                                userRepository.save(compUser);

                                Company c = new Company(compUser, name, email, website, description);
                                companyRepository.save(c);
                                existingNames.add(name.toLowerCase());

                                // Create a sample job for this company
                                String[] jobTitles = {"Software Engineer", "Frontend Developer", "Backend Developer", "QA Engineer", "Data Analyst", "DevOps Engineer"};
                                String[] requirementsList = {"Java, SQL, Git", "JavaScript, React, HTML, CSS", "Python, SQL, AWS, Docker", "Java, Selenium, Testing", "Python, SQL, Tableau, Excel", "AWS, Docker, Jenkins, Kubernetes"};
                                
                                int index = (int)(Math.random() * jobTitles.length);
                                String jobTitle = jobTitles[index];
                                String reqs = requirementsList[index];
                                String desc = "We are looking for a motivated " + jobTitle + " to join our engineering team at " + name + ". You will contribute to design, coding, testing, and continuous delivery of our product suite.";
                                Double salary = 8.0 + (int)(Math.random() * 12); // 8.0 to 19.0 LPA
                                String loc = (Math.random() > 0.5) ? "Hyderabad" : "Bangalore";

                                Job job = new Job(c, jobTitle, desc, reqs, salary, loc);
                                jobRepository.save(job);
                            }
                        }
                    }
                    System.out.println("[Seeding] Successfully loaded and seeded " + companies.size() + " companies from JSON.");
                } else {
                    System.err.println("[Seeding] Warning: companies_seed.json not found in classpath.");
                }
            } catch (Exception e) {
                System.err.println("[Seeding] Error loading seed companies: " + e.getMessage());
            }
        }
    }
}
