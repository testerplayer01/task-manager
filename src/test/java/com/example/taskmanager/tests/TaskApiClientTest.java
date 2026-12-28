package com.example.taskmanager.tests;

import com.example.taskmanager.api.TaskApiClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TaskApiClientTest {
    private TaskApiClient taskApiClient;
    private long taskId;

    @BeforeEach
    void  setUp()
    {
        taskApiClient = new TaskApiClient();
    }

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
