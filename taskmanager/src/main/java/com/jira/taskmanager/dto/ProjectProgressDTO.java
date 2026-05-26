package com.jira.taskmanager.dto;

public class ProjectProgressDTO {
    private ProjectDTO project;
    private long totalTasks;
    private long completedTasks;
    private double progressPercentage;

    // Constructors
    public ProjectProgressDTO() {}

    public ProjectProgressDTO(ProjectDTO project, long totalTasks, long completedTasks, double progressPercentage) {
        this.project = project;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.progressPercentage = progressPercentage;
    }

    // Getters and Setters
    public ProjectDTO getProject() {
        return project;
    }

    public void setProject(ProjectDTO project) {
        this.project = project;
    }

    public long getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(long totalTasks) {
        this.totalTasks = totalTasks;
    }

    public long getCompletedTasks() {
        return completedTasks;
    }

    public void setCompletedTasks(long completedTasks) {
        this.completedTasks = completedTasks;
    }

    public double getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(double progressPercentage) {
        this.progressPercentage = progressPercentage;
    }
}
