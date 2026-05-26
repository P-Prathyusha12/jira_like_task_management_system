package com.jira.taskmanager.service;

import com.jira.taskmanager.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TaskService {
    TaskDTO createTask(TaskCreateDTO taskCreateDTO);
    TaskDTO updateTask(Long id, TaskUpdateDTO taskUpdateDTO);
    TaskDTO getTaskById(Long id);
    
    // Pagination & Search
    Page<TaskDTO> getTasks(Long projectId, Long assignedUserId, String status, String priority, String keyword, Pageable pageable);
    
    List<TaskDTO> getTasksByProject(Long projectId);
    List<TaskDTO> getTasksByUser(Long userId);
    List<TaskDTO> getTasksByStatus(String status);
    
    // Comments
    TaskCommentDTO addComment(Long taskId, TaskCommentCreateDTO commentCreateDTO);
    List<TaskCommentDTO> getCommentsForTask(Long taskId);
    
    // Audit History
    List<TaskActivityDTO> getActivityHistory(Long taskId);
}
