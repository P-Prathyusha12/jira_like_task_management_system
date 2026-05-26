package com.jira.taskmanager.service.impl;

import com.jira.taskmanager.dto.ProjectCreateDTO;
import com.jira.taskmanager.dto.ProjectDTO;
import com.jira.taskmanager.dto.ProjectProgressDTO;
import com.jira.taskmanager.entity.Project;
import com.jira.taskmanager.entity.User;
import com.jira.taskmanager.entity.TaskStatus;
import com.jira.taskmanager.exception.ResourceNotFoundException;
import com.jira.taskmanager.repository.ProjectRepository;
import com.jira.taskmanager.repository.UserRepository;
import com.jira.taskmanager.repository.TaskRepository;
import com.jira.taskmanager.service.ProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, UserRepository userRepository, TaskRepository taskRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    public ProjectDTO createProject(ProjectCreateDTO projectCreateDTO) {
        logger.info("Creating a new project: '{}' by user ID: {}", projectCreateDTO.getName(), projectCreateDTO.getCreatedById());
        
        User creator = userRepository.findById(projectCreateDTO.getCreatedById())
                .orElseThrow(() -> new ResourceNotFoundException("Creator User not found with ID: " + projectCreateDTO.getCreatedById()));

        Project project = new Project(
                projectCreateDTO.getName(),
                projectCreateDTO.getDescription(),
                creator
        );

        Project savedProject = projectRepository.save(project);
        logger.info("Successfully created project with ID: {}", savedProject.getId());
        return convertToDTO(savedProject);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectDTO getProjectById(Long id) {
        logger.debug("Fetching project with ID: {}", id);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id));
        return convertToDTO(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDTO> getAllProjects() {
        logger.debug("Fetching all projects");
        return projectRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectProgressDTO getProjectProgress(Long id) {
        logger.info("Calculating progress metrics for project ID: {}", id);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id));

        long totalTasks = taskRepository.countByProjectId(id);
        long completedTasks = taskRepository.countByProjectIdAndStatus(id, TaskStatus.DONE);
        double progressPercentage = 0.0;

        if (totalTasks > 0) {
            progressPercentage = ((double) completedTasks / totalTasks) * 100.0;
            // Round to 2 decimal places
            progressPercentage = Math.round(progressPercentage * 100.0) / 100.0;
        }

        logger.debug("Project ID: {} has total tasks: {}, completed tasks: {}, progress: {}%", id, totalTasks, completedTasks, progressPercentage);
        return new ProjectProgressDTO(convertToDTO(project), totalTasks, completedTasks, progressPercentage);
    }

    private ProjectDTO convertToDTO(Project project) {
        return new ProjectDTO(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getCreatedBy() != null ? project.getCreatedBy().getId() : null,
                project.getCreatedBy() != null ? project.getCreatedBy().getName() : null,
                project.getCreatedAt()
        );
    }
}
