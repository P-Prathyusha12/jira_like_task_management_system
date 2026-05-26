package com.jira.taskmanager.service.impl;

import com.jira.taskmanager.dto.DashboardMetricsDTO;
import com.jira.taskmanager.entity.TaskStatus;
import com.jira.taskmanager.repository.ProjectRepository;
import com.jira.taskmanager.repository.TaskRepository;
import com.jira.taskmanager.service.DashboardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardServiceImpl.class);

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public DashboardServiceImpl(ProjectRepository projectRepository, TaskRepository taskRepository) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    public DashboardMetricsDTO getDashboardMetrics() {
        logger.info("Gathering system-wide dashboard metrics");

        long totalProjects = projectRepository.count();
        long totalTasks = taskRepository.count();
        long completedTasks = taskRepository.countByStatus(TaskStatus.DONE);
        long openTasks = taskRepository.countByStatus(TaskStatus.OPEN);
        long inProgressTasks = taskRepository.countByStatus(TaskStatus.IN_PROGRESS);
        long blockedTasks = taskRepository.countByStatus(TaskStatus.BLOCKED);

        // Pending is all tasks that are not DONE
        long pendingTasks = totalTasks - completedTasks;

        // Overdue tasks are not DONE and due date is in the past
        long overdueTasks = taskRepository.countByStatusNotAndDueDateBefore(TaskStatus.DONE, LocalDate.now());

        logger.debug("Dashboard calculated - Projects: {}, Tasks: {}, Completed: {}, Pending: {}, Overdue: {}", 
                totalProjects, totalTasks, completedTasks, pendingTasks, overdueTasks);

        return new DashboardMetricsDTO(
                totalProjects,
                totalTasks,
                completedTasks,
                pendingTasks,
                overdueTasks,
                openTasks,
                inProgressTasks,
                blockedTasks
        );
    }
}
