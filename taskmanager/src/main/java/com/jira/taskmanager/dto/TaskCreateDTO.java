package com.jira.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class TaskCreateDTO {

    @NotBlank(message = "Task title is required")
    @Size(max = 200, message = "Task title must not exceed 200 characters")
    private String title;

    private String description;

    @NotNull(message = "Project ID is required")
    private Long projectId;

    private String status; // Optional, can default to OPEN

    private String priority; // Optional, can default to MEDIUM

    private Long assignedUserId; // Optional

    private LocalDate dueDate; // Optional

    // Constructors
    public TaskCreateDTO() {}

    public TaskCreateDTO(String title, String description, Long projectId, String status, String priority, Long assignedUserId, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.projectId = projectId;
        this.status = status;
        this.priority = priority;
        this.assignedUserId = assignedUserId;
        this.dueDate = dueDate;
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

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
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
}
