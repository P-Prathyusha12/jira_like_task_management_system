package com.jira.taskmanager.dto;

import java.time.LocalDateTime;

public class TaskActivityDTO {
    private Long id;
    private Long taskId;
    private String activityType;
    private String oldValue;
    private String newValue;
    private Long updatedById;
    private String updatedByName;
    private LocalDateTime timestamp;

    // Constructors
    public TaskActivityDTO() {}

    public TaskActivityDTO(Long id, Long taskId, String activityType, String oldValue, String newValue,
                           Long updatedById, String updatedByName, LocalDateTime timestamp) {
        this.id = id;
        this.taskId = taskId;
        this.activityType = activityType;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.updatedById = updatedById;
        this.updatedByName = updatedByName;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public Long getUpdatedById() {
        return updatedById;
    }

    public void setUpdatedById(Long updatedById) {
        this.updatedById = updatedById;
    }

    public String getUpdatedByName() {
        return updatedByName;
    }

    public void setUpdatedByName(String updatedByName) {
        this.updatedByName = updatedByName;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
