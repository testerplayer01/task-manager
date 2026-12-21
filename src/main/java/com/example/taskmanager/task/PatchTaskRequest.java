package com.example.taskmanager.task;

import org.openapitools.jackson.nullable.JsonNullable;

public class PatchTaskRequest {
    private JsonNullable<String> title = JsonNullable.undefined();
    private JsonNullable<String> description =  JsonNullable.undefined();
    private JsonNullable<TaskStatus> status =  JsonNullable.undefined();

    public JsonNullable<String> getTitle() {
        return title;
    }
    public void setTitle(JsonNullable<String> title) {
        this.title = title;
    }

    public JsonNullable<String> getDescription() {
        return description;
    }
    public void setDescription(JsonNullable<String> description) {
        this.description = description;
    }

    public JsonNullable<TaskStatus> getStatus() {
        return status;
    }
    public void setStatus(JsonNullable<TaskStatus> status) {
        this.status = status;
    }
}
