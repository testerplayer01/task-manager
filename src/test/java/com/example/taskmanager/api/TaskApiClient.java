package com.example.taskmanager.api;

import com.example.taskmanager.config.TestConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class TaskApiClient {
    public TaskApiClient() {
        TestConfig.setupRestAssured();
    }

    public long createTask(String title, String description){
        Response response = given()
                .contentType(ContentType.JSON)
                .body(Map.of("title",title, "description",description))
                .when()
                .post("/api/tasks")
                .then()
                .log().all()
        .extract()
                .response();
        long id = response.jsonPath().getLong("id");
        return id;
    }

    public void deleteTask(long id){
        given()
        .when()
                .delete("/api/tasks/" + id)
                .then()
                .log().all()
                .statusCode(204);
    }
}
