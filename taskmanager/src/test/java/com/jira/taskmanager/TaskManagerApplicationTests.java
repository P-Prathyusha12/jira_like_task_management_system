package com.jira.taskmanager;

import com.jira.taskmanager.dto.ProjectCreateDTO;
import com.jira.taskmanager.dto.ProjectDTO;
import com.jira.taskmanager.dto.ProjectProgressDTO;
import com.jira.taskmanager.dto.UserCreateDTO;
import com.jira.taskmanager.dto.UserDTO;
import com.jira.taskmanager.entity.TaskStatus;
import com.jira.taskmanager.service.ProjectService;
import com.jira.taskmanager.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TaskManagerApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @Test
    void contextLoads() {
        // Basic context loading test to verify DI container configuration
    }

    @Test
    void testUserCreationAndFetch() {
        UserCreateDTO request = new UserCreateDTO("Test User", "test@example.com", "DEVELOPER");
        UserDTO response = userService.createUser(request);

        assertNotNull(response.getId());
        assertEquals("Test User", response.getName());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("DEVELOPER", response.getRole());

        UserDTO fetched = userService.getUserById(response.getId());
        assertEquals(response.getId(), fetched.getId());
    }

    @Test
    void testProjectProgressCalculationWithNoTasks() {
        UserDTO creator = userService.createUser(new UserCreateDTO("Manager John", "john@example.com", "MANAGER"));
        ProjectDTO project = projectService.createProject(new ProjectCreateDTO("New Initiative", "Description", creator.getId()));

        ProjectProgressDTO progress = projectService.getProjectProgress(project.getId());
        assertEquals(0, progress.getTotalTasks());
        assertEquals(0, progress.getCompletedTasks());
        assertEquals(0.0, progress.getProgressPercentage());
    }
}
