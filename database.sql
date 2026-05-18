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
                                       ('Grace', 'MANAGER'),
                                       ('Henry', 'DEV'),
                                       ('Irene', 'QA'),
                                       ('Jack', 'DEV'),
                                       ('Karen', 'MANAGER'),
                                       ('Leo', 'DEV'),
                                       ('Mona', 'QA'),
                                       ('Nathan', 'DEV'),
                                       ('Olivia', 'QA'),
                                       ('Paul', 'DEV'),
                                       ('Quentin', 'DEV'),
                                       ('Rachel', 'MANAGER'),
                                       ('Steve', 'QA'),
                                       ('Tom', 'DEV'),
                                       ('Uma', 'QA'),
                                       ('Victor', 'DEV'),
                                       ('Wendy', 'MANAGER'),
                                       ('Xavier', 'DEV'),
                                       ('Yara', 'QA'),
                                       ('Zack', 'DEV');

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
      2),
    ('API returns 500 error',
     'GET /api/users sometimes crashes',
     'CRITICAL','OPEN',2,8),

    ('Pagination incorrect',
     'Last page shows duplicated items',
     'MEDIUM','IN_PROGRESS',9,7),

    ('Memory leak in service',
     'RAM usage continuously increases',
     'CRITICAL','OPEN',1,10),

    ('Notification badge not updating',
     'Unread count remains unchanged',
     'LOW','TESTING',11,12),

    ('File upload fails',
     'Large files rejected incorrectly',
     'HIGH','IN_PROGRESS',3,13),

    ('Incorrect timezone display',
     'Times displayed in UTC instead of local',
     'MEDIUM','OPEN',5,14),

    ('Broken link in footer',
     'Privacy policy link returns 404',
     'LOW','DONE',6,15),

    ('Graph chart not rendering',
     'Statistics page blank',
     'HIGH','TESTING',7,16),

    ('User avatar upload slow',
     'Upload takes >15 seconds',
     'MEDIUM','OPEN',8,17),

    ('Settings not saved',
     'User preferences lost after refresh',
     'HIGH','IN_PROGRESS',9,18),

    ('OAuth login fails',
     'Google login throws exception',
     'CRITICAL','OPEN',10,19),

    ('Search performance degraded',
     'Query execution too slow',
     'HIGH','TESTING',11,20),

    ('Language switch broken',
     'Changing locale resets session',
     'MEDIUM','OPEN',12,21),

    ('Notification email duplicated',
     'Users receive multiple emails',
     'LOW','DONE',13,22),

    ('Role permission mismatch',
     'QA users can delete bugs',
     'CRITICAL','IN_PROGRESS',14,23);

INSERT INTO bug_comments (bug_id, user_id, text) VALUES
                                                     (1,2,'Investigating Chrome issue'),
                                                     (1,4,'Happens only after cache clear'),
                                                     (2,3,'Working on validation rules'),
                                                     (2,5,'QA confirmed issue reproducible'),
                                                     (3,6,'Mobile CSS fix pushed'),
                                                     (4,2,'Performance profiling started'),
                                                     (5,3,'Typo corrected'),
                                                     (6,6,'Stacktrace attached'),
                                                     (7,2,'Filter logic rewritten'),
                                                     (8,3,'Email service logs checked'),
                                                     (9,6,'Dark theme colors updated'),
                                                     (10,2,'Session timeout config reviewed'),

                                                     (10,8,'Backend exception identified'),
                                                     (12,2,'Hotfix planned'),
                                                     (12,7,'Pagination logic refactored'),
                                                     (14,10,'Heap dump analysis running'),
                                                     (14,12,'UI refresh issue fixed'),
                                                     (15,13,'Upload limit increased'),
                                                     (16,14,'Timezone conversion added'),
                                                     (17,15,'Link corrected'),
                                                     (18,16,'Chart library upgraded'),
                                                     (19,17,'Optimizing upload service'),
                                                     (20,18,'Preferences stored in DB'),
                                                     (21,19,'OAuth callback fixed'),
                                                     (22,20,'Query indexes added'),
                                                     (23,21,'Locale handling improved'),
                                                     (24,22,'Duplicate mail bug fixed'),
                                                     (25,23,'Permissions updated');


SELECT * FROM bugs;

