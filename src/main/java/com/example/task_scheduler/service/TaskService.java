package com.example.task_scheduler.service;

import com.example.task_scheduler.dto.TaskRequest;
import com.example.task_scheduler.dto.TaskResponse;
import com.example.task_scheduler.exception.TaskNotFoundException;
import com.example.task_scheduler.mapper.TaskMapper;
import com.example.task_scheduler.model.Task;
import com.example.task_scheduler.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskSchedulerService taskSchedulerService;

    public TaskService(TaskRepository taskRepository, TaskSchedulerService taskSchedulerService) {
        this.taskRepository = taskRepository;
        this.taskSchedulerService = taskSchedulerService;
    }

    public TaskResponse createTask(TaskRequest request) {
        Task task = TaskMapper.toEntity(request);
        Task saved = taskRepository.save(task);

        // Schedule it after saving
        taskSchedulerService.scheduleTask(saved);

        return TaskMapper.toResponse(saved);
    }

    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));

        // Cancel existing schedule before updating
        taskSchedulerService.cancelTask(id);

        TaskMapper.updateEntity(task, request);
        Task updated = taskRepository.save(task);

        // Re-schedule updated task
        taskSchedulerService.scheduleTask(updated);

        return TaskMapper.toResponse(updated);
    }

    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(TaskMapper::toResponse)
                .collect(Collectors.toList());
    }

    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
        return TaskMapper.toResponse(task);
    }

    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        // Cancel scheduled task before deleting
        taskSchedulerService.cancelTask(id);

        taskRepository.delete(task);
    }
}
