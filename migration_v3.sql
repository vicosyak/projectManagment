-- Міграція до версії з файлами (вкладення завдань і артефакти версій у БД). Виконайте ОДИН раз від імені root
-- після migration_v2.sql. Раніше вкладення в застосунку не використовувались, тому таблиця attachments очищається.
USE projects_db;

DELETE FROM attachments;
ALTER TABLE attachments
    DROP COLUMN file_path,
    ADD COLUMN file_size   BIGINT NOT NULL AFTER file_name,
    ADD COLUMN content     LONGBLOB NOT NULL AFTER file_size,
    ADD COLUMN uploaded_by INT NULL AFTER content,
    ADD CONSTRAINT fk_attachments_user FOREIGN KEY (uploaded_by) REFERENCES users(id) ON DELETE SET NULL;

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

ALTER TABLE versions DROP COLUMN artifact_path;
