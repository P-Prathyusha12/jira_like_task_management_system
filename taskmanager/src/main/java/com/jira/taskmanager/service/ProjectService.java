package com.jira.taskmanager.service;

import com.jira.taskmanager.dto.ProjectCreateDTO;
import com.jira.taskmanager.dto.ProjectDTO;
import com.jira.taskmanager.dto.ProjectProgressDTO;

import java.util.List;

public interface ProjectService {
    ProjectDTO createProject(ProjectCreateDTO projectCreateDTO);
    ProjectDTO getProjectById(Long id);
    List<ProjectDTO> getAllProjects();
    ProjectProgressDTO getProjectProgress(Long id);
}
