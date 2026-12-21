package com.example.taskmanager.task;

import jakarta.persistence.*;

@Entity //обозначает сущность базы данных.
@Table(name = "tasks") //задаёт имя таблицы.
public class Task {
    @Id //обозначает первичный ключ.
    @GeneratedValue(strategy = GenerationType.IDENTITY) //поручает PostgreSQL генерировать ID.
    private Long id;
    private String title;
    private String description;

    @Enumerated(EnumType.STRING) //сохраняет в PostgreSQL текстовые значения статуса
    private TaskStatus status =  TaskStatus.NEW; //по умолчанию статус новых задач

    public Task() {}
    public Task(String title, String description) {
        this.title = title;
        this.description = description;
    }
    public Long getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }
    public void setTitle(String title) {
        if (title != null && !title.isBlank()) {
            this.title = title;
        }
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }
    public void setStatus(TaskStatus status) {
        this.status = status;
    }

}
