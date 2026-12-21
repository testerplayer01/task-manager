package com.example.taskmanager.task;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task addTask(String title, String description) {
        return taskRepository.save(new Task(title, description));
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(Long id) {
        return taskRepository
                .findById(id)
                .orElseThrow (()-> new TaskNotFoundException("Task with id " + id + " not found"));
    }

    public void deleteTaskById(Long id) {
               taskRepository
                .findById(id)
                .orElseThrow (()-> new TaskNotFoundException("Task with id " + id + " not found"));
        taskRepository.deleteById(id);
    }

    public Task updateTask(Long id, String title, String description, TaskStatus status) {
        Task task = taskRepository.findById(id)
                .orElseThrow (()-> new TaskNotFoundException("Task with id " + id + " not found"));
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status);
        return taskRepository.save(task);
    }

    public List<Task> searchTasksByTitle(String title) {
        return taskRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Task> searchTaskByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status);
    }

    public List<Task> searchTasks(String title, TaskStatus status) {
        if (title != null && status != null) {
            return taskRepository.findByTitleContainingIgnoreCaseAndStatus(title, status);
        }
        if (title != null) {
            return taskRepository.findByTitleContainingIgnoreCase(title);
        }
        if (status != null) {
            return taskRepository.findByStatus(status);
        }
        return taskRepository.findAll();
    }

    public Task patchTask(Long id, PatchTaskRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow (()-> new TaskNotFoundException("Task with id " + id + " not found"));
        if (request.getTitle().isPresent()) { //проверяем передано ли поле
            String title = request.getTitle().get();

            if (title == null || title.isBlank()) {
                throw new IllegalArgumentException("Title must not be blank");
            }
            task.setTitle(title); //если поле отсутствует, существующий title без изменений
        }
        if (request.getDescription().isPresent()) {
            task.setDescription(request.getDescription().get());
        }
        if (request.getStatus().isPresent()) {
            TaskStatus status = request.getStatus().get();

            if (status == null) {
                throw new IllegalArgumentException("Status must not be null");
            }

            task.setStatus(status);
        }
        return taskRepository.save(task);
    }
}
