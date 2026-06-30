package com.example.placement.service;

import com.example.placement.entity.Job;
import com.example.placement.repository.JobRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class JobExpiryScheduler {

    private final JobRepository jobRepository;

    public JobExpiryScheduler(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    // Runs once a day at midnight, and also every 2 minutes for instant testing verification
    @Scheduled(cron = "0 0 0 * * ?")
    @Scheduled(fixedRate = 120000)
    public void checkJobExpirations() {
        LocalDate today = LocalDate.now();
        List<Job> activeJobs = jobRepository.findByActiveTrue();
        
        int expiredCount = 0;
        for (Job job : activeJobs) {
            if (job.getExpiryDate() != null && job.getExpiryDate().isBefore(today)) {
                job.setActive(false);
                jobRepository.save(job);
                expiredCount++;
            }
        }
        
        if (expiredCount > 0) {
            System.out.println("[Scheduler] Checked job deadlines. Marked " + expiredCount + " jobs as EXPIRED.");
        }
    }
}
