package com.example.taskmanager.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByTitleContainingIgnoreCase(String title);
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByTitleContainingIgnoreCaseAndStatus(String title, TaskStatus status);
}
