-- Міграція існуючої бази projects_db зі старої версії схеми. Виконайте ОДИН раз від імені root.
-- (Якщо даних немає, простіше виконати DROP DATABASE projects_db; і запустити database_schema.sql.)
USE projects_db;

CREATE TABLE IF NOT EXISTS project_members (
    project_id INT NOT NULL,
    user_id    INT NOT NULL,
    role       ENUM('MANAGER','MEMBER') NOT NULL DEFAULT 'MEMBER',
    added_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id, user_id),
    CONSTRAINT fk_pm_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    CONSTRAINT fk_pm_user    FOREIGN KEY (user_id)    REFERENCES users(id)    ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS iterations (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    project_id INT NOT NULL,
    name       VARCHAR(150) NOT NULL,
    phase      ENUM('INCEPTION','ELABORATION','CONSTRUCTION','TRANSITION') NULL,
    start_date DATE NOT NULL,
    end_date   DATE NOT NULL,
    CONSTRAINT chk_iter_dates CHECK (end_date >= start_date),
    CONSTRAINT fk_iter_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
) ENGINE=InnoDB;

ALTER TABLE tasks
    ADD COLUMN iteration_id INT NULL AFTER project_id,
    ADD CONSTRAINT fk_tasks_iteration FOREIGN KEY (iteration_id) REFERENCES iterations(id) ON DELETE SET NULL;

-- Автори існуючих проєктів стають менеджерами, виконавці завдань — учасниками
INSERT IGNORE INTO project_members (project_id, user_id, role)
    SELECT id, manager_id, 'MANAGER' FROM projects;
INSERT IGNORE INTO project_members (project_id, user_id, role)
    SELECT DISTINCT project_id, assignee_id, 'MEMBER' FROM tasks WHERE assignee_id IS NOT NULL;
