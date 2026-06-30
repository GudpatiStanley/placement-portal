package com.example.placement.controller;

import com.example.placement.entity.Job;
import com.example.placement.service.PlacementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobRestController {

    private final PlacementService placementService;

    public JobRestController(PlacementService placementService) {
        this.placementService = placementService;
    }

    @GetMapping
    public ResponseEntity<Page<Job>> getJobs(
            @RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "minSalary", required = false) Double minSalary,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Job> jobs = placementService.getJobs(query, minSalary, pageable);
        return ResponseEntity.ok(jobs);
    }
}
