package com.ncc.timesheet.service;

import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Service
@Slf4j
public class DynamicSchedulerService {
    private final ThreadPoolTaskScheduler taskScheduler;
    private final Map<String, ScheduledFuture<?>> scheduledJobs = new ConcurrentHashMap<>();
    private final Map<String, Runnable> jobHandlers = new ConcurrentHashMap<>();

    public DynamicSchedulerService(ThreadPoolTaskScheduler taskScheduler) {
        this.taskScheduler = taskScheduler;
    }

    @PostConstruct
    void registerDefaultJobs() {
//        jobHandlers.put("timesheetReminder",
//                () -> log.info("Sending timesheet reminders")
//        );
//
//        jobHandlers.put(
//                "absenceReminder",
//                () -> log.info("Sending absence reminders")
//        );

        jobHandlers.put(
                "dailyReport",
                () -> log.info("Generating daily report")
        );
        schedule("dailyReport", "0 0 9 * * *");

    }

    public synchronized void schedule(String jobName, String cronExpression) {
        Runnable handler = jobHandlers.get(jobName);

        if (handler == null) {
            throw new IllegalArgumentException(
                    "Unknown job: " + jobName
            );
        }
        cancel(jobName);

        Runnable task = () -> {
            try {
                log.info("Starting job: {}", jobName);
                handler.run();
                log.info("Finished job: {}", jobName);
            } catch (Exception exception) {
                log.error("Job failed: {}", jobName, exception);
            }
        };

        ScheduledFuture<?> future =
                taskScheduler.schedule(
                        task,
                        new CronTrigger(
                                cronExpression,
                                ZoneId.of("Asia/Ho_Chi_Minh")
                        )
                );

        if (future == null) {
            throw new IllegalArgumentException("Invalid or unavailable schedule");
        }

        scheduledJobs.put(jobName, future);

        log.info(
                "Scheduled job '{}' with cron '{}'",
                jobName,
                cronExpression
        );
    }

    public synchronized void cancel(String jobName) {
        ScheduledFuture<?> future = scheduledJobs.remove(jobName);

        if (future != null) {
            future.cancel(false);
            log.info("Cancelled job: {}", jobName);
        }
    }

    public Set<String> getScheduledJobs() {
        return Set.copyOf(scheduledJobs.keySet());
    }
}
