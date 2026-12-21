package com.example.taskmanager.task;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<Task> getAllTasks(){
        return taskService.getAllTasks();
    }

    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id){
        return taskService.getTaskById(id);
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody CreateTaskRequest request) {
        Task createdTask = taskService.addTask(
                request.getTitle(),
                request.getDescription()
        );
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdTask);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @Valid @RequestBody UpdateTaskRequest request) {
        Task updatedTask = taskService.updateTask(
                id,
                request.getTitle(),
                request.getDescription(),
                request.getStatus()
        );
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(updatedTask);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTaskById(id);
        return  ResponseEntity
                .noContent()
                .build();
    }

    @GetMapping("/search")
    public List<Task> searchByTasks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) TaskStatus status) {
        return taskService.searchTasks(title,  status);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Task> patchTask(
            @PathVariable Long id,
            @RequestBody PatchTaskRequest request) {
        Task updatedTask = taskService.patchTask(id, request);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(updatedTask);
    }
}
