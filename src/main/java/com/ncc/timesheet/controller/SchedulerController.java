package com.ncc.timesheet.controller;

import com.ncc.timesheet.service.DynamicSchedulerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RequestMapping("/scheduler")
@RestController
@RequiredArgsConstructor
public class SchedulerController {
    private final DynamicSchedulerService schedulerService;

    @PutMapping("/{jobName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> updateSchedule(
            @PathVariable String jobName,
            @RequestParam String cron) {

        schedulerService.schedule(jobName, cron);

        return ResponseEntity.ok(
                "Job '" + jobName + "' scheduled successfully"
        );
    }

    @DeleteMapping("/{jobName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> cancelJob(
            @PathVariable String jobName) {

        schedulerService.cancel(jobName);

        return ResponseEntity.ok(
                "Job '" + jobName + "' cancelled successfully"
        );
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Set<String>> getScheduledJobs() {
        return ResponseEntity.ok(schedulerService.getScheduledJobs());
    }
}
