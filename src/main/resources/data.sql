INSERT INTO tasks (title, description, status, priority, due_date, created_at, updated_at) VALUES
('Design task database schema', 'Create the tasks table with constraints and timestamp columns.', 'DONE', 'HIGH', '2026-06-20', TIMESTAMP '2026-05-25 09:00:00', TIMESTAMP '2026-05-25 10:30:00');

INSERT INTO tasks (title, description, status, priority, due_date, created_at, updated_at) VALUES
('Build CRUD REST endpoints', 'Implement create, read, update and delete operations for tasks.', 'DONE', 'HIGH', '2026-06-24', TIMESTAMP '2026-05-25 10:45:00', TIMESTAMP '2026-05-25 13:20:00');

INSERT INTO tasks (title, description, status, priority, due_date, created_at, updated_at) VALUES
('Add request validation', 'Validate required fields and return clear 400 responses for invalid requests.', 'DONE', 'MEDIUM', '2026-06-26', TIMESTAMP '2026-05-25 13:30:00', TIMESTAMP '2026-05-25 14:15:00');

INSERT INTO tasks (title, description, status, priority, due_date, created_at, updated_at) VALUES
('Implement title search', 'Allow users to search tasks by a case-insensitive title fragment.', 'IN_PROGRESS', 'MEDIUM', '2026-06-28', TIMESTAMP '2026-05-25 14:30:00', TIMESTAMP '2026-05-25 15:10:00');

INSERT INTO tasks (title, description, status, priority, due_date, created_at, updated_at) VALUES
('Add sorting options', 'Support sorting task lists by title, status, priority, due date and creation date.', 'IN_PROGRESS', 'LOW', '2026-06-30', TIMESTAMP '2026-05-25 15:15:00', TIMESTAMP '2026-05-25 16:00:00');

INSERT INTO tasks (title, description, status, priority, due_date, created_at, updated_at) VALUES
('Write integration tests', 'Cover task creation, validation errors, not found responses and search behavior.', 'TODO', 'HIGH', '2026-07-03', TIMESTAMP '2026-05-25 16:05:00', TIMESTAMP '2026-05-25 16:05:00');

INSERT INTO tasks (title, description, status, priority, due_date, created_at, updated_at) VALUES
('Document API examples', 'Add README examples for Postman, curl and H2 SQL queries.', 'TODO', 'MEDIUM', '2026-07-05', TIMESTAMP '2026-05-25 16:15:00', TIMESTAMP '2026-05-25 16:15:00');

INSERT INTO tasks (title, description, status, priority, due_date, created_at, updated_at) VALUES
('Prepare GitHub repository', 'Create a clean commit history and publish the project for internship applications.', 'TODO', 'LOW', '2026-07-08', TIMESTAMP '2026-05-25 16:30:00', TIMESTAMP '2026-05-25 16:30:00');
