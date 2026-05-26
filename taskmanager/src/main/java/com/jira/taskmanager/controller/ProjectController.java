package com.jira.taskmanager.controller;

import com.jira.taskmanager.dto.ProjectCreateDTO;
import com.jira.taskmanager.dto.ProjectDTO;
import com.jira.taskmanager.dto.ProjectProgressDTO;
import com.jira.taskmanager.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects")
@Tag(name = "Project Management", description = "APIs for creating, tracking, and measuring progress of projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @Operation(summary = "Create a new project", description = "Creates a project inside the organization")
    @ApiResponse(responseCode = "201", description = "Project created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request or creator user not found")
    public ResponseEntity<ProjectDTO> createProject(@Valid @RequestBody ProjectCreateDTO projectCreateDTO) {
        ProjectDTO createdProject = projectService.createProject(projectCreateDTO);
        return new ResponseEntity<>(createdProject, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List all projects", description = "Retrieves all projects created inside the system")
    @ApiResponse(responseCode = "200", description = "Project list retrieved successfully")
    public ResponseEntity<List<ProjectDTO>> getAllProjects() {
        List<ProjectDTO> projects = projectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project details by ID", description = "Fetches a project by its unique database ID")
    @ApiResponse(responseCode = "200", description = "Project details retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Project not found")
    public ResponseEntity<ProjectDTO> getProjectById(@PathVariable Long id) {
        ProjectDTO project = projectService.getProjectById(id);
        return ResponseEntity.ok(project);
    }

    @GetMapping("/{id}/progress")
    @Operation(summary = "Calculate project completion progress", description = "Calculates the percentage of completed tasks under this project")
    @ApiResponse(responseCode = "200", description = "Project progress calculated successfully")
    @ApiResponse(responseCode = "404", description = "Project not found")
    public ResponseEntity<ProjectProgressDTO> getProjectProgress(@PathVariable Long id) {
        ProjectProgressDTO progress = projectService.getProjectProgress(id);
        return ResponseEntity.ok(progress);
    }
}
