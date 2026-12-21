package com.example.taskmanager.task;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class TaskApiTest {
    private long taskId;

    //Упаковываем POST в отдельный метод
    private long createTestTask(String title, String description) {
        var responce = given()
                .contentType(ContentType.JSON)
                .body("""
        {
            "title": "%s",
            "description": "%s"
        }
        """.formatted(title, description))
                .when()
                .post("/api/tasks")
                .then()
                .log().all()
                .statusCode(201)
                .extract()
                .response();
                taskId = responce
                        .jsonPath()
                        .getLong("id");

                responce.then()
                .contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("title", equalTo(title))
                .body("description", equalTo(description));

                return taskId;
    }

    @BeforeEach
    public void setup() {
        RestAssured.baseURI = "http://localhost:8080";
    }

    //Если созданных задач больше 0, то происходит вызов AfterEach
    @AfterEach
    public void teardown() {
        if (taskId > 0) {
            given()
                    .when()
                    .delete("/api/tasks/" + taskId)
                    .then()
                    .statusCode(204);
        }
    }

    @Test
    void getAllTasks_shouldReturn200() {
        given()
                .when()
                .get("/api/tasks")
                .then()
                .contentType(ContentType.JSON)
                .body("id", everyItem(notNullValue()))
                .body("title", everyItem(not(isEmptyOrNullString())))
                .body("description", everyItem(not(isEmptyOrNullString())))
                .statusCode(200);
    }

    @Test
    void getTaskById_shouldReturnTask(){
        taskId = createTestTask("Ave", "Maria");

        given()
        .when()
                .get("/api/tasks/" +  taskId)
                .then()
                .contentType(ContentType.JSON)
                .body("id", equalTo((int) taskId))
                .body("title", equalTo("Ave"))
                .body("description", equalTo("Maria"))
                .statusCode(200);
    }

    @Test
    void searchTasksByTitle_shouldReturnMatchingTasks(){
        taskId = given()
        .contentType(ContentType.JSON)
                .body("""
        {
            "title": "Test task",
            "description": "Created with REST Assured"
        }
        """)
                .when()
                .post("/api/tasks")
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("title", equalTo("Test task"))
                .body("description", equalTo("Created with REST Assured"))
                .statusCode(201)
                .extract()
                .jsonPath()
                .getLong("id");

        given()
                .queryParam("title", "Test")
                .when()
                .get("/api/tasks/search")
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .statusCode(200)
                .body("title", hasItem(equalTo("Test task")))
                .body("description", hasItem(equalTo("Created with REST Assured")));
    }

    @Test
    void updateTask_shouldReturnUpdatedTask(){
        taskId = createTestTask("Ave", "Dva");

        given()
        .contentType(ContentType.JSON)
                .body("""
{
 "title": "Update task",
 "description": "Updated with REST Assured"
 }
""")
                .when()
                .put("/api/tasks/" +  taskId)
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .body("id", equalTo((int) taskId))
                .body("title", equalTo("Update task"))
                .body("description", equalTo("Updated with REST Assured"))
                .statusCode(200);

        given()
                .when()
                .get("/api/tasks/" + taskId)
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .body("id", equalTo((int) taskId))
                .body("title", equalTo("Update task"))
                .body("description", equalTo("Updated with REST Assured"))
                .statusCode(200);
    }

    @Test
    void deleteTask_shouldReturnNoContent(){
        taskId = createTestTask("Delete isolation test", "Create delete");
        given()
        .when()
                .delete("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(204);

        given()
        .when()
                .get("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(404);

        taskId = 0;
    }

    @Test
    void getTaskById_shouldReturn404WhenTaskNotFound(){
        given()
        .when()
                .get("/api/tasks/9999")
                .then()
                .log().all()
                .statusCode(404)
                .body("error", equalTo("Not Found"));
    }

    @Test
    void createTask_shouldReturn400WhenTitleIsBlank(){
        given()
        .contentType(ContentType.JSON)
                .body("""
        {
            "title": "",
            "description": "Created with REST Assured"
        }
        """)
                .when()
                .post("/api/tasks")
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .body("error", equalTo("Bad Request"))
                .body("status", equalTo(400));
    }

    @Test
    void updateTask_shouldReturn404WhenTaskNotFound(){
        given()
        .contentType(ContentType.JSON)
                .body("""
        {
            "title": "Ave",
            "description": "Created with REST Assured"
        }
        """)
                .when()
                .put("/api/tasks/9999")
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .body("error", equalTo("Not Found"))
                .body("status", equalTo(404))
                .statusCode(404);
    }

    @Test
    void searchTasksByTitle_shouldIgnoreCase(){
        taskId = createTestTask("Learn Java", "Created with REST Assured");

        given()
                .queryParam("title", "java")
                .when()
                .get("/api/tasks/search")
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .statusCode(200)
                .body("title", hasItem(equalTo("Learn Java")))
                .body("description", hasItem(equalTo("Created with REST Assured")));
    }

    @Test
    void searchTasksByTitle_shouldReturnEmptyListWhenNoMatches(){
        given()
                .queryParam("title", "QWEERTY55")
                .when()
                .get("/api/tasks/search")
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .statusCode(200)
                .body("size()", equalTo(0));
    }

    @Test
    void searchTasks_shouldFilterByTitle(){
        taskId = createTestTask("Learn Java", "Created with REST Assured");

        given()
                .queryParam("status", "NEW")
                .when()
                .get("/api/tasks/search")
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .body("status", hasItem(equalTo("NEW")));


    }

    @Test
    void searchTasks_shouldFilterByTitleAndStatus(){
        taskId = createTestTask("Learn Java", "Created with REST Assured");
        given()
                .queryParam("status","NEW")
                .queryParam("title", "Java")
                .when()
                .get("/api/tasks/search")
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .statusCode(200)
                .body("status", hasItem("NEW"))
                .body("title", hasItem("Learn Java"))
                .body("description", hasItem("Created with REST Assured"));
    }

    @Test
    void searchTasks_shouldReturnAllWhenNoFilters(){
        taskId = createTestTask("Learn Java", "Created with REST Assured");

        given()
                .when()
                .get("/api/tasks/search")
                .then()
                .log().all()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("title", hasItem(equalTo("Learn Java")))
                .body("description", hasItem(equalTo("Created with REST Assured")));
    }

    @Test
    void searchTasks_shouldReturn400WhenStatusIsInvalid(){
        given()
                .queryParam("status", "INVALID")
        .when()
                .get("/api/tasks/search")
                .then()
                .log().all()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("Bad Request"));
    }

    @Test
    void createTask_shouldReturn400WhenTitleIsEmpty(){
        given()
                .contentType(ContentType.JSON)
                .body("""
        {
            "title": "",
            "description": "Created with REST Assured"
        }
        """)
                .when()
                .post("/api/tasks")
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .body("error", equalTo("Bad Request"))
                .body("status", equalTo(400));
    }
    @Test
    void patchTask_shouldUpdateOnlyStatus(){
        taskId = createTestTask("Original title", "Original description");
        given()
        .contentType(ContentType.JSON)
                .body("""
                         {
                          "status": "DONE"
                         }""")
                .when()
                .patch("/api/tasks/" + taskId)
                .then()
                .log().all()
                .contentType(ContentType.JSON)
                .statusCode(200)
                .body("status", equalTo("DONE"))
                .body("title", equalTo("Original title"))
                .body("description", equalTo("Original description"));
    }
    @Test
    void patchTask_shouldUpdateOnlyTitle(){
        taskId = createTestTask("Original title", "Original description");
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                        "title": "Updated title"
                        }""")
                .when()
                .patch("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("title", equalTo("Updated title"))
                .body("description", equalTo("Original description"))
                .body("status", equalTo("NEW"));
    }
    @Test
    void patchTask_shouldClearDescription(){
        taskId = createTestTask("Original title", "Original description");
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                        "description": null
                        }""")
                .when()
                .patch("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("description", equalTo(null))
                .body("status", equalTo("NEW"))
                .body("title", equalTo("Original title"));
    }
    @Test
    void patchTask_shouldNotChangeAnythingWhenRequestIsEmpty(){
        taskId = createTestTask("Original title", "Original description");
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                        
                        }""")
                .when()
                .patch("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("description", equalTo("Original description"))
                .body("status", equalTo("NEW"))
                .body("title", equalTo("Original title"));
    }
    @Test
    void patchTask_shouldReturn400WhenTitleIsBlank(){
        taskId = createTestTask("Original title", "Original description");
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                        "title": ""
                        }""")
                .when()
                .patch("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("Bad Request"))
                .body("message", equalTo("Title must not be blank"))
                .body("status", equalTo(400));
    }
    @Test
    void createTask_shouldReturn400WhenJsonIsMalformed(){
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "title": "Ave",
                                            "description": "Created with REST Assured",
                                                            "status": "NEW"
                """)
                .when()
                .post("/api/tasks")
                .then()
                .log().all()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("Bad Request"))
                .body("status", equalTo(400));
    }
    @Test
    void taskLifecycle_shouldWorkCorrectly(){
        taskId = createTestTask("Smoke test task", "Testing full lifecycle");
        given()
                .when()
                .get("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("title", equalTo("Smoke test task"))
                .body("description", equalTo("Testing full lifecycle"));

        given()
                .contentType(ContentType.JSON)
                .body("""
{
"status": "IN_PROGRESS"
}""")
                .when()
                .patch("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("title", equalTo("Smoke test task"))
                .body("description", equalTo("Testing full lifecycle"))
                .body("status", equalTo("IN_PROGRESS"));

        given()
                .contentType(ContentType.JSON)
                .body("""
{
"title": "Smoke test task new",
"description": "Testing full lifecycle new",
"status": "NEW"
}""")
                .when()
                .put("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("title", equalTo("Smoke test task new"))
                .body("description", equalTo("Testing full lifecycle new"))
                .body("status", equalTo("NEW"));

        given()
                .when()
                .delete("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(204);
        taskId = 0;

        given()
                .when()
                .get("/api/tasks/" + taskId)
                .then()
                .log().all()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("error", equalTo("Not Found"));
    }
}
