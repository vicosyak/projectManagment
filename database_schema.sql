CREATE DATABASE IF NOT EXISTS projects_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE projects_db;

-- Користувачі (пароль зберігається лише у вигляді хеша)
CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(150) NOT NULL,
    role          ENUM('MANAGER','MEMBER') NOT NULL DEFAULT 'MEMBER',
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Проєкти; manager_id — автор проєкту (адміністратор)
CREATE TABLE IF NOT EXISTS projects (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(200) NOT NULL,
    description TEXT,
    methodology ENUM('AGILE','KANBAN','RUP') NOT NULL DEFAULT 'KANBAN',
    manager_id  INT NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_projects_manager FOREIGN KEY (manager_id)
        REFERENCES users(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Команда проєкту: доступ до проєкту мають лише його учасники
CREATE TABLE IF NOT EXISTS project_members (
    project_id INT NOT NULL,
    user_id    INT NOT NULL,
    role       ENUM('MANAGER','MEMBER') NOT NULL DEFAULT 'MEMBER',
    added_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id, user_id),
    CONSTRAINT fk_pm_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    CONSTRAINT fk_pm_user    FOREIGN KEY (user_id)    REFERENCES users(id)    ON DELETE CASCADE
) ENGINE=InnoDB;

-- Ітерації (спринти Agile / ітерації RUP з фазою)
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

-- Версії (релізи)
CREATE TABLE IF NOT EXISTS versions (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    project_id    INT NOT NULL,
    version_name  VARCHAR(50) NOT NULL,
    released_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_version (project_id, version_name),
    CONSTRAINT fk_versions_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Завдання: видаляються каскадно разом із проєктом
CREATE TABLE IF NOT EXISTS tasks (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    project_id   INT NOT NULL,
    iteration_id INT NULL,
    version_id   INT NULL,
    assignee_id  INT NULL,
    title        VARCHAR(255) NOT NULL,
    description  TEXT,
    status       ENUM('TODO','IN_PROGRESS','DONE') NOT NULL DEFAULT 'TODO',
    priority     ENUM('LOW','MEDIUM','HIGH') NOT NULL DEFAULT 'MEDIUM',
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tasks_project_status (project_id, status),
    CONSTRAINT fk_tasks_project   FOREIGN KEY (project_id)   REFERENCES projects(id)   ON DELETE CASCADE,
    CONSTRAINT fk_tasks_iteration FOREIGN KEY (iteration_id) REFERENCES iterations(id) ON DELETE SET NULL,
    CONSTRAINT fk_tasks_version   FOREIGN KEY (version_id)   REFERENCES versions(id)   ON DELETE SET NULL,
    CONSTRAINT fk_tasks_assignee  FOREIGN KEY (assignee_id)  REFERENCES users(id)      ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Виконувані файли (артефакти) версій: зберігаються в БД, тому доступні всім клієнтам
CREATE TABLE IF NOT EXISTS version_artifacts (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    version_id  INT NOT NULL,
    file_name   VARCHAR(255) NOT NULL,
    file_size   BIGINT NOT NULL,
    content     LONGBLOB NOT NULL,
    uploaded_by INT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_artifacts_version FOREIGN KEY (version_id)  REFERENCES versions(id) ON DELETE CASCADE,
    CONSTRAINT fk_artifacts_user    FOREIGN KEY (uploaded_by) REFERENCES users(id)    ON DELETE SET NULL
) ENGINE=InnoDB;

-- Вкладені файли завдань: видаляються разом із завданням
CREATE TABLE IF NOT EXISTS attachments (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    task_id     INT NOT NULL,
    file_name   VARCHAR(255) NOT NULL,
    file_size   BIGINT NOT NULL,
    content     LONGBLOB NOT NULL,
    uploaded_by INT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attachments_task FOREIGN KEY (task_id)     REFERENCES tasks(id) ON DELETE CASCADE,
    CONSTRAINT fk_attachments_user FOREIGN KEY (uploaded_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Обліковий запис застосунку (збігається з db.properties; для віддаленого доступу замініть 'localhost' на '%')
CREATE USER IF NOT EXISTS 'pm_user'@'localhost' IDENTIFIED BY 'pm_password';
GRANT SELECT, INSERT, UPDATE, DELETE ON projects_db.* TO 'pm_user'@'localhost';
