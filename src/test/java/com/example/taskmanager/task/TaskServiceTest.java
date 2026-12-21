package com.example.taskmanager.task;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) //подключает Mockito к JUnit.
public class TaskServiceTest {
    @Mock //создаёт имитацию TaskRepository.
    private TaskRepository taskRepository;
    @InjectMocks //создаёт TaskService и передаёт ему mock-объект.
    private TaskService taskService;

    @Test
    void addTask_shouldSaveAndReturnTask(){
        Task task = new Task("New Task", "TaskTaskTask");
        when(taskRepository.save(any(Task.class)))
                .thenReturn(task);

        Task resultTask = taskService.addTask("New Task", "TaskTaskTask");

        assertEquals("New Task",    resultTask.getTitle());
        assertEquals( "TaskTaskTask", resultTask.getDescription());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void getAllTasks_shouldReturnAllTasks(){
        List<Task> tasks = List.of(
                new Task("New Task", "Description"),
                new Task("New Task2", "Description2")
        );
        when(taskRepository.findAll()).thenReturn(tasks);
        List<Task> resultTasks = taskService.getAllTasks();

        assertEquals(tasks, resultTasks);
        assertEquals(tasks.size(), resultTasks.size());
        assertEquals(tasks.get(0).getTitle(), resultTasks.get(0).getTitle());
        assertEquals(tasks.get(1).getTitle(), resultTasks.get(1).getTitle());
        verify(taskRepository).findAll();
    }

    @Test
    void getTaskById_shouldReturnTask() {
        Task task = new Task("New Task", "Description");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Task result = taskService.getTaskById(1L);

        assertEquals("New Task", result.getTitle());
        assertEquals("Description", result.getDescription());
        verify(taskRepository).findById(1L);
    }

    @Test
    void getTaskById_shouldThrowExceptionWhenTaskNotFound() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> taskService.getTaskById(1L)
        );
        assertEquals("Task with id 1 not found", exception.getMessage());
        verify(taskRepository).findById(1L);
    }

    @Test
    void deleteTaskById_shouldDeleteTask() {
        Task task = new Task("New Task", "Description");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.deleteTaskById(1L);

        verify(taskRepository).findById(1L);
        verify(taskRepository).deleteById(1L);
    }

    @Test
    void deleteTaskById_shouldThrowExceptionWhenTaskNotFound() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> taskService.deleteTaskById(1L)
        );

        assertEquals("Task with id 1 not found", exception.getMessage());
        verify(taskRepository, never()).deleteById(1L);
    }

    @Test
    void updateTask_shouldUpdateAndReturnTask() {
        Task task = new Task("New Task", "Description");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Task resultTask = taskService.updateTask(1L, "New Task2", "Description2", TaskStatus.NEW);

        assertEquals("New Task2", resultTask.getTitle());
        assertEquals("Description2", resultTask.getDescription());
        verify(taskRepository).findById(1L);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void updateTask_shouldThrowExceptionWhenTaskNotFound(){
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> taskService.updateTask(1L, "New Task2", "Description2",  TaskStatus.NEW)
        );
        assertEquals("Task with id 1 not found", exception.getMessage());
        verify(taskRepository, never()).save(any(Task.class));

    }
}
