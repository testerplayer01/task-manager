package com.example.taskmanager.tests;

import com.example.taskmanager.api.TaskApiClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.example.taskmanager.config.BrowserConfig;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Description;


import java.util.UUID;

@Epic("Task Manager")
@Feature("UI Integration")
public class TaskIntegrationTest {
    private TaskApiClient taskApiClient;
    private long taskId;
    private String taskTitle;

    @BeforeEach
    public void setUp(){
        taskApiClient = new TaskApiClient();
        BrowserConfig.setup();
        open("http://127.0.0.1:8000");
    }

    @Story("Display API-created task in UI")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a task created through the API is displayed correctly in the user interface")
    @Test
    void createTask_shouldBeVisibleInUI(){
        taskTitle = "Integration task" + UUID.randomUUID();
        taskId = taskApiClient.createTask(taskTitle, "Create through API");
        refresh();

        String taskSelector = ".task-row[data-task='" +  taskId + "']";

        $(taskSelector).shouldBe(visible);
        $(taskSelector + " .task-name")
                .shouldHave(exactText(taskTitle));
        $(taskSelector + " .task-badge.todo")
                .shouldBe(visible)
                .shouldHave(text("Не начата"));
    }

    @AfterEach
    void tearDown(){
        if (taskId > 0){
            taskApiClient.deleteTask(taskId);
        }
        closeWebDriver();
    }

}
