package com.jira.taskmanager.controller;

import com.jira.taskmanager.dto.*;
import com.jira.taskmanager.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@Tag(name = "Task Management", description = "APIs for creating, updating, assigning, commenting, and auditing tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @Operation(summary = "Create a new task", description = "Creates a new task inside a specific project")
    @ApiResponse(responseCode = "201", description = "Task created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request or project not found")
    public ResponseEntity<TaskDTO> createTask(@Valid @RequestBody TaskCreateDTO taskCreateDTO) {
        TaskDTO createdTask = taskService.createTask(taskCreateDTO);
        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update task details", description = "Updates details of a task (title, status, priority, assignee, due date) and logs audits")
    @ApiResponse(responseCode = "200", description = "Task updated successfully and audit activity logged")
    @ApiResponse(responseCode = "404", description = "Task or updater user not found")
    @ApiResponse(responseCode = "400", description = "Invalid update inputs")
    public ResponseEntity<TaskDTO> updateTask(@PathVariable Long id, @Valid @RequestBody TaskUpdateDTO taskUpdateDTO) {
        TaskDTO updatedTask = taskService.updateTask(id, taskUpdateDTO);
        return ResponseEntity.ok(updatedTask);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task details by ID", description = "Retrieves the complete details of a task including overdue status")
    @ApiResponse(responseCode = "200", description = "Task details retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public ResponseEntity<TaskDTO> getTaskById(@PathVariable Long id) {
        TaskDTO task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    @GetMapping
    @Operation(summary = "Search and Paginate Tasks", description = "Queries tasks with dynamic filters (project, user, status, priority, full-text keyword) and custom sorting/pagination")
    @ApiResponse(responseCode = "200", description = "Paginated list of tasks retrieved successfully")
    public ResponseEntity<Page<TaskDTO>> getTasks(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long assignedUserId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort.Direction direction = Sort.Direction.fromString(sortDir.toUpperCase());
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<TaskDTO> tasks = taskService.getTasks(projectId, assignedUserId, status, priority, keyword, pageable);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/project/{projectId}")
    @Operation(summary = "List tasks by project", description = "Retrieves all tasks under a specific project")
    @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Project not found")
    public ResponseEntity<List<TaskDTO>> getTasksByProject(@PathVariable Long projectId) {
        List<TaskDTO> tasks = taskService.getTasksByProject(projectId);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "List tasks assigned to a user", description = "Retrieves all tasks assigned to a specific user")
    @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<List<TaskDTO>> getTasksByUser(@PathVariable Long userId) {
        List<TaskDTO> tasks = taskService.getTasksByUser(userId);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "List tasks by status", description = "Retrieves tasks filtered by status (OPEN, IN_PROGRESS, BLOCKED, DONE)")
    @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully")
    @ApiResponse(responseCode = "400", description = "Invalid status string")
    public ResponseEntity<List<TaskDTO>> getTasksByStatus(@PathVariable String status) {
        List<TaskDTO> tasks = taskService.getTasksByStatus(status);
        return ResponseEntity.ok(tasks);
    }

    // Task Comments API
    @PostMapping("/{taskId}/comments")
    @Operation(summary = "Add a comment to a task", description = "Adds a comment from a specific user onto a task and logs comments activity")
    @ApiResponse(responseCode = "201", description = "Comment added successfully")
    @ApiResponse(responseCode = "404", description = "Task or User not found")
    public ResponseEntity<TaskCommentDTO> addComment(@PathVariable Long taskId, @Valid @RequestBody TaskCommentCreateDTO commentCreateDTO) {
        TaskCommentDTO createdComment = taskService.addComment(taskId, commentCreateDTO);
        return new ResponseEntity<>(createdComment, HttpStatus.CREATED);
    }

    @GetMapping("/{taskId}/comments")
    @Operation(summary = "List all comments on a task", description = "Retrieves all comments associated with a task in chronological order")
    @ApiResponse(responseCode = "200", description = "Comments retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public ResponseEntity<List<TaskCommentDTO>> getCommentsForTask(@PathVariable Long taskId) {
        List<TaskCommentDTO> comments = taskService.getCommentsForTask(taskId);
        return ResponseEntity.ok(comments);
    }

    // Task Activities API (Audit Trail)
    @GetMapping("/{taskId}/activities")
    @Operation(summary = "Get task audit history", description = "Retrieves complete audit trail of modifications made to this task in reverse chronological order")
    @ApiResponse(responseCode = "200", description = "Audit trail history retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public ResponseEntity<List<TaskActivityDTO>> getActivityHistory(@PathVariable Long taskId) {
        List<TaskActivityDTO> activities = taskService.getActivityHistory(taskId);
        return ResponseEntity.ok(activities);
    }
}
