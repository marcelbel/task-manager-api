INSERT INTO tasks (title, description, status, due_date, created_at, updated_at)
VALUES
    ('Design task database schema', 'Create the tasks table with constraints and timestamp columns.', 'DONE', '2026-06-20', TIMESTAMP '2026-05-25 09:00:00', TIMESTAMP '2026-05-25 10:30:00'),
    ('Build CRUD REST endpoints', 'Implement CRUD', 'DONE', '2026-06-24', TIMESTAMP '2026-05-25 10:45:00', TIMESTAMP '2026-05-25 13:20:00'),
    ('Add request validation', 'Validate required fields and return clear 400 responses for invalid requests.', 'DONE', '2026-06-26', TIMESTAMP '2026-05-25 13:30:00', TIMESTAMP '2026-05-25 14:15:00'),
    ('Implement title search', 'Allow users to search tasks by a case-insensitive title fragment.', 'IN_PROGRESS', '2026-06-28', TIMESTAMP '2026-05-25 14:30:00', TIMESTAMP '2026-05-25 15:10:00'),
    ('Add sorting options', 'Support sorting task lists by title, status, due date and creation date.', 'IN_PROGRESS', '2026-06-30', TIMESTAMP '2026-05-25 15:15:00', TIMESTAMP '2026-05-25 16:00:00');