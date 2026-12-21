package com.example.taskmanager.task;

import com.example.taskmanager.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(GlobalExceptionHandler.class)
@WebMvcTest(TaskController.class) //Говорит Spring загрузить MVC-часть приложения для тестирования конкретного контроллера.При этом не загружается полноценный слой базы данных и все сервисы приложения.
public class TaskControllerTest {
    @Autowired //Spring автоматически предоставляет инструмент, с помощью которого будем отправлять тестовые HTTP-запросы.
    private MockMvc mockMvc;
    @MockitoBean //Создаёт mock-объект TaskService и помещает его в Spring-контекст вместо настоящего сервиса.
    private TaskService taskService;

    @Test
    void getAllTasks_shouldReturnTasks()  throws Exception {
        //Готовим тестовые данные
        Task task = new Task("Learn Java", "Practice MockMvc");
        //Делаем операции
        when(taskService.getAllTasks())
                .thenReturn(List.of(task));
        //Выполняем запрос и делаем проверки
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Learn Java"))
                .andExpect(jsonPath("$[0].description").value("Practice MockMvc"));
    }
    @Test
    void getTaskById_shouldReturnTask()  throws Exception {
        Task task = new Task("Learn Java", "Practice MockMvc");

        when(taskService.getTaskById(5L)).thenReturn(task);

        mockMvc.perform(get("/api/tasks/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Learn Java"))
                .andExpect(jsonPath("$.description").value("Practice MockMvc"));
    }
    @Test
    void createTask_shouldReturnCreatedTask()   throws Exception {
        Task task = new Task("Learn Java", "Practice MockMvc");

        when(taskService.addTask("Learn Java", "Practice MockMvc")).thenReturn(task);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "title": "Learn Java",
                        "description": "Practice MockMvc"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Learn Java"))
                .andExpect(jsonPath("$.description").value("Practice MockMvc"));
    }
    @Test
    void updateTask_shouldReturnUpdatedTask()  throws Exception {
        Task task = new Task("Learn Java", "Practice MockMvc");

        when(taskService.updateTask(5L, "Learn Java", "Practice MockMvc", TaskStatus.NEW)).thenReturn(task);

        mockMvc.perform(put("/api/tasks/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                        "title": "Learn Java",
                        "description": "Practice MockMvc",
                        "status": "NEW"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Learn Java"))
                .andExpect(jsonPath("$.description").value("Practice MockMvc"));
    }
    @Test
    void deleteTask_shouldReturnNoContent()   throws Exception {
        mockMvc.perform(delete("/api/tasks/5"))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTaskById(5L);
    }
    @Test
    void getTaskById_shouldReturn404WhenTaskNotFound()   throws Exception {
        when(taskService.getTaskById(99L))
                .thenThrow(new TaskNotFoundException("Task with id 99 not found"));

        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(99L));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Task with id 99 not found"));
    }
    @Test
    void createTask_shouldReturn400WhenTitleIsBlank() throws  Exception {
        //Здесь мы не настраиваем when(taskService...): при невалидном DTO Spring должен отклонить запрос ещё до вызова TaskService.
        mockMvc.perform(post("/api/tasks")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                {
                "title": "",
                "description": "Practice MockMvc"
                }
        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("title must not be blank"));
    }
}
