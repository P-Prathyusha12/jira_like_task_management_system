package com.jira.taskmanager.service.impl;

import com.jira.taskmanager.dto.*;
import com.jira.taskmanager.entity.*;
import com.jira.taskmanager.exception.BusinessException;
import com.jira.taskmanager.exception.ResourceNotFoundException;
import com.jira.taskmanager.repository.*;
import com.jira.taskmanager.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskServiceImpl.class);
    
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TaskCommentRepository commentRepository;
    private final TaskActivityRepository activityRepository;

    public TaskServiceImpl(TaskRepository taskRepository, UserRepository userRepository,
                           ProjectRepository projectRepository, TaskCommentRepository commentRepository,
                           TaskActivityRepository activityRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.commentRepository = commentRepository;
        this.activityRepository = activityRepository;
    }

    @Override
    public TaskDTO createTask(TaskCreateDTO taskCreateDTO) {
        logger.info("Creating task: '{}' under project ID: {}", taskCreateDTO.getTitle(), taskCreateDTO.getProjectId());

        Project project = projectRepository.findById(taskCreateDTO.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + taskCreateDTO.getProjectId()));

        User assignee = null;
        if (taskCreateDTO.getAssignedUserId() != null) {
            assignee = userRepository.findById(taskCreateDTO.getAssignedUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee User not found with ID: " + taskCreateDTO.getAssignedUserId()));
        }

        TaskStatus status = TaskStatus.OPEN;
        if (taskCreateDTO.getStatus() != null) {
            try {
                status = TaskStatus.valueOf(taskCreateDTO.getStatus().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Invalid task status: " + taskCreateDTO.getStatus());
            }
        }

        TaskPriority priority = TaskPriority.MEDIUM;
        if (taskCreateDTO.getPriority() != null) {
            try {
                priority = TaskPriority.valueOf(taskCreateDTO.getPriority().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Invalid task priority: " + taskCreateDTO.getPriority());
            }
        }

        Task task = new Task(
                taskCreateDTO.getTitle(),
                taskCreateDTO.getDescription(),
                status,
                priority,
                assignee,
                project,
                taskCreateDTO.getDueDate()
        );

        Task savedTask = taskRepository.save(task);
        
        // Log task creation in activities
        TaskActivity activity = new TaskActivity(savedTask, "TASK_CREATED", null, "Task created with status " + status, project.getCreatedBy());
        activityRepository.save(activity);

        logger.info("Successfully created task with ID: {}", savedTask.getId());
        return convertToDTO(savedTask);
    }

    @Override
    public TaskDTO updateTask(Long id, TaskUpdateDTO taskUpdateDTO) {
        logger.info("Updating task ID: {} by user ID: {}", id, taskUpdateDTO.getUpdatedById());

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + id));

        User updater = userRepository.findById(taskUpdateDTO.getUpdatedById())
                .orElseThrow(() -> new ResourceNotFoundException("Updater User not found with ID: " + taskUpdateDTO.getUpdatedById()));

        List<TaskActivity> activitiesToSave = new ArrayList<>();

        // Audit Title
        if (taskUpdateDTO.getTitle() != null && !taskUpdateDTO.getTitle().equals(task.getTitle())) {
            activitiesToSave.add(new TaskActivity(task, "TITLE_CHANGE", task.getTitle(), taskUpdateDTO.getTitle(), updater));
            task.setTitle(taskUpdateDTO.getTitle());
        }

        // Audit Description
        if (taskUpdateDTO.getDescription() != null && !taskUpdateDTO.getDescription().equals(task.getDescription())) {
            activitiesToSave.add(new TaskActivity(task, "DESCRIPTION_CHANGE", task.getDescription(), taskUpdateDTO.getDescription(), updater));
            task.setDescription(taskUpdateDTO.getDescription());
        }

        // Audit Status
        if (taskUpdateDTO.getStatus() != null) {
            TaskStatus newStatus;
            try {
                newStatus = TaskStatus.valueOf(taskUpdateDTO.getStatus().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Invalid task status: " + taskUpdateDTO.getStatus());
            }
            if (newStatus != task.getStatus()) {
                activitiesToSave.add(new TaskActivity(task, "STATUS_CHANGE", task.getStatus().name(), newStatus.name(), updater));
                task.setStatus(newStatus);
            }
        }

        // Audit Priority
        if (taskUpdateDTO.getPriority() != null) {
            TaskPriority newPriority;
            try {
                newPriority = TaskPriority.valueOf(taskUpdateDTO.getPriority().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Invalid task priority: " + taskUpdateDTO.getPriority());
            }
            if (newPriority != task.getPriority()) {
                activitiesToSave.add(new TaskActivity(task, "PRIORITY_CHANGE", task.getPriority().name(), newPriority.name(), updater));
                task.setPriority(newPriority);
            }
        }

        // Audit Assignee
        if (taskUpdateDTO.getAssignedUserId() != null) {
            if (task.getAssignedUser() == null || !taskUpdateDTO.getAssignedUserId().equals(task.getAssignedUser().getId())) {
                User newAssignee = userRepository.findById(taskUpdateDTO.getAssignedUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("New Assignee User not found with ID: " + taskUpdateDTO.getAssignedUserId()));
                
                String oldAssigneeVal = task.getAssignedUser() != null ? task.getAssignedUser().getName() : "Unassigned";
                activitiesToSave.add(new TaskActivity(task, "ASSIGNEE_CHANGE", oldAssigneeVal, newAssignee.getName(), updater));
                task.setAssignedUser(newAssignee);
            }
        } else if (taskUpdateDTO.getAssignedUserId() == null && task.getAssignedUser() != null) {
            // Check if explicitly unassigning (or we can assume if payload contains null or we handle it based on client intent. We assume if payload is null, it wants to unassign)
            activitiesToSave.add(new TaskActivity(task, "ASSIGNEE_CHANGE", task.getAssignedUser().getName(), "Unassigned", updater));
            task.setAssignedUser(null);
        }

        // Audit Due Date
        if (taskUpdateDTO.getDueDate() != null) {
            if (task.getDueDate() == null || !taskUpdateDTO.getDueDate().equals(task.getDueDate())) {
                String oldDateVal = task.getDueDate() != null ? task.getDueDate().format(DateTimeFormatter.ISO_LOCAL_DATE) : "None";
                String newDateVal = taskUpdateDTO.getDueDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
                activitiesToSave.add(new TaskActivity(task, "DUE_DATE_CHANGE", oldDateVal, newDateVal, updater));
                task.setDueDate(taskUpdateDTO.getDueDate());
            }
        }

        Task updatedTask = taskRepository.save(task);
        activityRepository.saveAll(activitiesToSave);
        logger.info("Successfully updated task ID: {} with {} logged activities", id, activitiesToSave.size());

        return convertToDTO(updatedTask);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskDTO getTaskById(Long id) {
        logger.debug("Fetching task with ID: {}", id);
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + id));
        return convertToDTO(task);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TaskDTO> getTasks(Long projectId, Long assignedUserId, String status, String priority, String keyword, Pageable pageable) {
        logger.debug("Querying tasks with filters - Project: {}, User: {}, Status: {}, Priority: {}, Keyword: {}", 
                projectId, assignedUserId, status, priority, keyword);
        
        Specification<Task> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (projectId != null) {
                predicates.add(cb.equal(root.get("project").get("id"), projectId));
            }
            if (assignedUserId != null) {
                predicates.add(cb.equal(root.get("assignedUser").get("id"), assignedUserId));
            }
            if (status != null && !status.trim().isEmpty()) {
                try {
                    TaskStatus taskStatus = TaskStatus.valueOf(status.trim().toUpperCase());
                    predicates.add(cb.equal(root.get("status"), taskStatus));
                } catch (IllegalArgumentException e) {
                    throw new BusinessException("Invalid filter status: " + status);
                }
            }
            if (priority != null && !priority.trim().isEmpty()) {
                try {
                    TaskPriority taskPriority = TaskPriority.valueOf(priority.trim().toUpperCase());
                    predicates.add(cb.equal(root.get("priority"), taskPriority));
                } catch (IllegalArgumentException e) {
                    throw new BusinessException("Invalid filter priority: " + priority);
                }
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                String matchStr = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), matchStr),
                        cb.like(cb.lower(root.get("description")), matchStr)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return taskRepository.findAll(spec, pageable).map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDTO> getTasksByProject(Long projectId) {
        logger.debug("Fetching tasks for project ID: {}", projectId);
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with ID: " + projectId);
        }
        return taskRepository.findByProjectId(projectId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDTO> getTasksByUser(Long userId) {
        logger.debug("Fetching tasks for user ID: {}", userId);
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
        return taskRepository.findByAssignedUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDTO> getTasksByStatus(String status) {
        logger.debug("Fetching tasks for status: {}", status);
        TaskStatus taskStatus;
        try {
            taskStatus = TaskStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Invalid task status: " + status);
        }
        return taskRepository.findByStatus(taskStatus).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public TaskCommentDTO addComment(Long taskId, TaskCommentCreateDTO commentCreateDTO) {
        logger.info("Adding comment to task ID: {} by user ID: {}", taskId, commentCreateDTO.getUserId());
        
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + taskId));

        User user = userRepository.findById(commentCreateDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + commentCreateDTO.getUserId()));

        TaskComment comment = new TaskComment(task, user, commentCreateDTO.getCommentText());
        TaskComment savedComment = commentRepository.save(comment);

        // Also log activity
        TaskActivity activity = new TaskActivity(task, "COMMENT_ADDED", null, "Added comment: " + truncate(commentCreateDTO.getCommentText(), 30), user);
        activityRepository.save(activity);

        logger.info("Successfully added comment ID: {}", savedComment.getId());
        return convertCommentToDTO(savedComment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskCommentDTO> getCommentsForTask(Long taskId) {
        logger.debug("Fetching comments for task ID: {}", taskId);
        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Task not found with ID: " + taskId);
        }
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
                .map(this::convertCommentToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskActivityDTO> getActivityHistory(Long taskId) {
        logger.debug("Fetching activity logs for task ID: {}", taskId);
        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Task not found with ID: " + taskId);
        }
        return activityRepository.findByTaskIdOrderByTimestampDesc(taskId).stream()
                .map(this::convertActivityToDTO)
                .collect(Collectors.toList());
    }

    private TaskDTO convertToDTO(Task task) {
        boolean isOverdue = false;
        if (task.getStatus() != TaskStatus.DONE && task.getDueDate() != null) {
            isOverdue = task.getDueDate().isBefore(LocalDate.now());
        }

        return new TaskDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus().name(),
                task.getPriority().name(),
                task.getAssignedUser() != null ? task.getAssignedUser().getId() : null,
                task.getAssignedUser() != null ? task.getAssignedUser().getName() : null,
                task.getProject().getId(),
                task.getProject().getName(),
                task.getDueDate(),
                isOverdue,
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    private TaskCommentDTO convertCommentToDTO(TaskComment comment) {
        return new TaskCommentDTO(
                comment.getId(),
                comment.getTask().getId(),
                comment.getUser() != null ? comment.getUser().getId() : null,
                comment.getUser() != null ? comment.getUser().getName() : "Unknown User",
                comment.getCommentText(),
                comment.getCreatedAt()
        );
    }

    private TaskActivityDTO convertActivityToDTO(TaskActivity activity) {
        return new TaskActivityDTO(
                activity.getId(),
                activity.getTask().getId(),
                activity.getActivityType(),
                activity.getOldValue(),
                activity.getNewValue(),
                activity.getUpdatedBy() != null ? activity.getUpdatedBy().getId() : null,
                activity.getUpdatedBy() != null ? activity.getUpdatedBy().getName() : "System",
                activity.getTimestamp()
        );
    }

    private String truncate(String text, int length) {
        if (text == null) return "";
        if (text.length() <= length) return text;
        return text.substring(0, length - 3) + "...";
    }
}
