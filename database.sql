CREATE DATABASE vaadin;
USE vaadin;

CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(100),
                       role ENUM('DEV','QA','MANAGER')
    );


CREATE TABLE bugs (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      title VARCHAR(200),
                      description TEXT,
                      severity ENUM('LOW','MEDIUM','HIGH','CRITICAL'),
    status ENUM('OPEN','IN_PROGRESS','TESTING','DONE'),
    reporter_id BIGINT,
    assignee_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (reporter_id) REFERENCES users(id),
    FOREIGN KEY (assignee_id) REFERENCES users(id)
);

CREATE TABLE bug_comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bug_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    text TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bug_id) REFERENCES bugs(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO users (username, role) VALUES
                                       ('Alice', 'MANAGER'),
                                       ('Bob', 'DEV'),
                                       ('Charlie', 'DEV'),
                                       ('Diana', 'QA'),
                                       ('Ethan', 'QA'),
                                       ('Frank', 'DEV'),
                                       ('Grace', 'MANAGER');

INSERT INTO bugs
(title, description, severity, status, reporter_id, assignee_id)
VALUES
    ('Login button not working',
      'Clicking login does nothing on Chrome browser',
      'CRITICAL',
      'OPEN',
      4,
      2),

    ('Registration form validation error',
      'Email validation allows invalid addresses',
      'HIGH',
      'IN_PROGRESS',
      5,
      3),

    ('UI layout breaks on mobile',
      'Navbar overlaps content on small screens',
      'MEDIUM',
      'TESTING',
      4,
      6),

    ('Slow dashboard loading',
      'Dashboard takes more than 10 seconds to load',
      'HIGH',
      'OPEN',
      1,
      2),

    ('Typo in homepage title',
      'Misspelled company name on homepage',
      'LOW',
      'DONE',
      5,
      3),

    ('Export CSV feature fails',
      'Export button throws server error',
      'CRITICAL',
      'IN_PROGRESS',
      4,
      6),

    ('Search filter not applied',
      'Filtering bugs by status does not update grid',
      'MEDIUM',
      'OPEN',
      5,
      2),

    ('Password reset email missing',
      'Reset email not sent to users',
      'HIGH',
      'TESTING',
      1,
      3),

    ('Dark mode styling issue',
      'Text invisible in dark theme',
      'LOW',
      'DONE',
      4,
      6),

    ('Session timeout too short',
      'Users logged out after 2 minutes inactivity',
      'MEDIUM',
      'OPEN',
      5,
      2);

SELECT * FROM bugs;

