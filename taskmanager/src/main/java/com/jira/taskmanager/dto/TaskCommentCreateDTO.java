package com.jira.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TaskCommentCreateDTO {

    @NotBlank(message = "Comment text must not be blank")
    private String commentText;

    @NotNull(message = "User ID who comments is required")
    private Long userId;

    // Constructors
    public TaskCommentCreateDTO() {}

    public TaskCommentCreateDTO(String commentText, Long userId) {
        this.commentText = commentText;
        this.userId = userId;
    }

    // Getters and Setters
    public String getCommentText() {
        return commentText;
    }

    public void setCommentText(String commentText) {
        this.commentText = commentText;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
