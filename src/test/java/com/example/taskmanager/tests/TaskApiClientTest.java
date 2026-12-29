package com.example.taskmanager.tests;

import com.example.taskmanager.api.TaskApiClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Description;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("Task Manager")
@Feature("Task API")
public class TaskApiClientTest {
    private TaskApiClient taskApiClient;
    private long taskId;

    @BeforeEach
    void  setUp()
    {
        taskApiClient = new TaskApiClient();
    }

    @Story("Create task")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a task can be created through the API and its ID is returned")
    @Test
    void createTask_shouldReturnId(){
        taskId = taskApiClient.createTask("One", "Two");
        assertTrue(taskId > 0);
    }

    @AfterEach
    void deleteTestTask(){
        if(taskId > 0){
        taskApiClient.deleteTask(taskId);
        taskId = 0;
        }
    }
}
