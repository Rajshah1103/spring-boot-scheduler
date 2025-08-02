package com.example.task_scheduler.dto;

import java.time.LocalDateTime;

public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime scheduledTime;
    private String status;

    public TaskResponse(Long id, String title, String description, LocalDateTime scheduledTime, String status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.scheduledTime = scheduledTime;
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public String getStatus() {
        return status;
    }
}
