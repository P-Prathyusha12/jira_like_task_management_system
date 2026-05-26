package com.jira.taskmanager.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class TaskUpdateDTO {

    @Size(max = 200, message = "Task title must not exceed 200 characters")
    private String title;

    private String description;

    private String status;

    private String priority;

    private Long assignedUserId;

    private LocalDate dueDate;

    @NotNull(message = "updatedById is required to audit who made this change")
    private Long updatedById;

    // Constructors
    public TaskUpdateDTO() {}

    public TaskUpdateDTO(String title, String description, String status, String priority, Long assignedUserId, LocalDate dueDate, Long updatedById) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.assignedUserId = assignedUserId;
        this.dueDate = dueDate;
        this.updatedById = updatedById;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Long getAssignedUserId() {
        return assignedUserId;
    }

    public void setAssignedUserId(Long assignedUserId) {
        this.assignedUserId = assignedUserId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Long getUpdatedById() {
        return updatedById;
    }

    public void setUpdatedById(Long updatedById) {
        this.updatedById = updatedById;
    }
}
