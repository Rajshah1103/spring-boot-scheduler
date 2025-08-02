package com.example.task_scheduler.mapper;

import com.example.task_scheduler.dto.TaskRequest;
import com.example.task_scheduler.dto.TaskResponse;
import com.example.task_scheduler.model.Task;

public class TaskMapper {

    public static Task toEntity (TaskRequest request) {
        return new Task(
                request.getTitle(),
                request.getDescription(),
                request.getScheduledTime(),
                "PENDING", // default status
                request.getCronExpression()
        );
    }

    public static TaskResponse toResponse (Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getScheduledTime(),
                task.getStatus()
        );
    }

    public static void updateEntity (Task task, TaskRequest request) {
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setScheduledTime(request.getScheduledTime());
        task.setCronExpression(request.getCronExpression());
    }
}
