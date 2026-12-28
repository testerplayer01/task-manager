package com.example.taskmanager.config;

import io.restassured.RestAssured;

public class TestConfig {
    public static void setupRestAssured() {
        RestAssured.baseURI = "http://localhost:8080";
    }
}
