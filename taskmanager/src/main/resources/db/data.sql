USE jira_task_manager;

-- Delete data in reverse dependency order to avoid foreign key errors
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE task_activities;
TRUNCATE TABLE task_comments;
TRUNCATE TABLE tasks;
TRUNCATE TABLE projects;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- Insert Seed Users
INSERT INTO users (id, name, email, role, created_at) VALUES
(1, 'Alice Smith', 'alice@enterprise.com', 'ADMIN', NOW() - INTERVAL 10 DAY),
(2, 'Bob Jones', 'bob@enterprise.com', 'MANAGER', NOW() - INTERVAL 9 DAY),
(3, 'Charlie Brown', 'charlie@enterprise.com', 'DEVELOPER', NOW() - INTERVAL 8 DAY),
(4, 'Diana Prince', 'diana@enterprise.com', 'DEVELOPER', NOW() - INTERVAL 8 DAY);

-- Insert Seed Projects
INSERT INTO projects (id, name, description, created_by, created_at) VALUES
(1, 'Project Phoenix', 'Redesign of the core enterprise dashboard and user experience.', 1, NOW() - INTERVAL 5 DAY),
(2, 'Project Apollo', 'Migration of database from legacy infrastructure to modern MySQL cluster.', 2, NOW() - INTERVAL 4 DAY);

-- Insert Seed Tasks
INSERT INTO tasks (id, title, description, status, priority, assigned_user_id, project_id, due_date, created_at, updated_at) VALUES
(1, 'Setup Spring Boot skeleton', 'Initialize the Spring Boot 3 Maven structure and verify dependencies.', 'DONE', 'CRITICAL', 3, 1, CURDATE() - INTERVAL 1 DAY, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY),
(2, 'Create database entities and schema', 'Map the MySQL tables into JPA @Entity classes.', 'IN_PROGRESS', 'HIGH', 3, 1, CURDATE() + INTERVAL 2 DAY, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY),
(3, 'Design UI mockups for Dashboard', 'Sketch initial wireframes for user interface and navigation flow.', 'BLOCKED', 'MEDIUM', 4, 1, CURDATE() + INTERVAL 5 DAY, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 1 DAY),
(4, 'Perform database indexing assessment', 'Evaluate performance of slow queries and add missing indexes.', 'OPEN', 'LOW', 2, 2, CURDATE() + INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY),
(5, 'Resolve memory leak in legacy batch job', 'Locate and fix the heap memory issues running on server 2.', 'OPEN', 'HIGH', NULL, 2, CURDATE() - INTERVAL 2 DAY, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY);

-- Insert Seed Comments
INSERT INTO task_comments (id, task_id, user_id, comment_text, created_at) VALUES
(1, 1, 3, 'Skeleton generated successfully, basic dependencies added.', NOW() - INTERVAL 4 DAY + INTERVAL 2 HOUR),
(2, 1, 1, 'Looks good. Let us make sure OpenAPI documentation is integrated.', NOW() - INTERVAL 3 DAY),
(3, 3, 4, 'Awaiting approval of design style guide before final drawing.', NOW() - INTERVAL 1 DAY);

-- Insert Seed Activities
INSERT INTO task_activities (id, task_id, activity_type, old_value, new_value, updated_by, timestamp) VALUES
(1, 1, 'STATUS_CHANGE', 'OPEN', 'IN_PROGRESS', 3, NOW() - INTERVAL 4 DAY + INTERVAL 1 HOUR),
(2, 1, 'STATUS_CHANGE', 'IN_PROGRESS', 'DONE', 3, NOW() - INTERVAL 3 DAY),
(3, 3, 'STATUS_CHANGE', 'OPEN', 'IN_PROGRESS', 4, NOW() - INTERVAL 2 DAY),
(4, 3, 'STATUS_CHANGE', 'IN_PROGRESS', 'BLOCKED', 4, NOW() - INTERVAL 1 DAY);
