package com.example.task_scheduler.service;

import com.example.task_scheduler.model.Task;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.Trigger;
import org.springframework.scheduling.TriggerContext;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Service
public class TaskSchedulerService {

    @Autowired
    private ThreadPoolTaskScheduler taskScheduler;

    private final Map<Long, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();

    public void scheduleTask(Task task) {
        Runnable taskRunnable = () -> {
            log.info("Executing task: {}", task.getTitle());
            // Task execution logic here
        };

        ScheduledFuture<?> future;

        if (task.getCronExpression() != null && !task.getCronExpression().isEmpty()) {
            CronTrigger cronTrigger = new CronTrigger(task.getCronExpression());
            future = taskScheduler.schedule(taskRunnable, cronTrigger);
        } else if (task.getScheduledTime() != null) {
            Date date = Date.from(task.getScheduledTime().atZone(ZoneId.systemDefault()).toInstant());
            future = taskScheduler.schedule(taskRunnable, date);
        } else {
            log.warn("Task {} has neither cronExpression nor scheduledTime. Skipping.", task.getId());
            return;
        }

        scheduledTasks.put(task.getId(), future);
        log.info("Scheduled task {} successfully", task.getId());
    }

    public void cancelTask(Long taskId) {
        ScheduledFuture<?> future = scheduledTasks.get(taskId);
        if (future != null && !future.isCancelled()) {
            future.cancel(true);
            scheduledTasks.remove(taskId);
            log.info("Cancelled task with ID: {}", taskId);
        } else {
            log.warn("Task ID {} not found or already cancelled.", taskId);
        }
    }
}
