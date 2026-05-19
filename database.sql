DROP DATABASE vaadin;

CREATE DATABASE vaadin;
USE vaadin;



CREATE TABLE roles (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(100) NOT NULL UNIQUE,
                       role_id BIGINT,

                       CONSTRAINT fk_users_role
                           FOREIGN KEY (role_id) REFERENCES roles(id)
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

                      CONSTRAINT fk_bugs_reporter
                          FOREIGN KEY (reporter_id) REFERENCES users(id),

                      CONSTRAINT fk_bugs_assignee
                          FOREIGN KEY (assignee_id) REFERENCES users(id)
);

CREATE TABLE bug_comments (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,

                              bug_id BIGINT NOT NULL,
                              user_id BIGINT NOT NULL,

                              text TEXT NOT NULL,
                              created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                              CONSTRAINT fk_comments_bug
                                  FOREIGN KEY (bug_id) REFERENCES bugs(id),

                              CONSTRAINT fk_comments_user
                                  FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO roles (name) VALUES
                             ('DEV'),
                             ('QA'),
                             ('MANAGER');

INSERT INTO users (username, role_id) VALUES
                                          ('Alice', 3),
                                          ('Bob', 1),
                                          ('Charlie', 1),
                                          ('Diana', 2),
                                          ('Ethan', 2),
                                          ('Frank', 1),
                                          ('Grace', 3),
                                          ('Henry', 1),
                                          ('Irene', 2),
                                          ('Jack', 1),
                                          ('Karen', 3),
                                          ('Leo', 1),
                                          ('Mona', 2),
                                          ('Nathan', 1),
                                          ('Olivia', 2),
                                          ('Paul', 1),
                                          ('Quentin', 1),
                                          ('Rachel', 3),
                                          ('Steve', 2),
                                          ('Tom', 1),
                                          ('Uma', 2),
                                          ('Victor', 1),
                                          ('Wendy', 3),
                                          ('Xavier', 1),
                                          ('Yara', 2),
                                          ('Zack', 1);
INSERT INTO bugs
(title, description, severity, status, reporter_id, assignee_id)
VALUES

    ('Login button not working on Chrome',
     'Clicking login does nothing after form submit',
     'CRITICAL','OPEN',4,2),

    ('Password reset email not sent',
     'Users never receive reset email from SMTP service',
     'CRITICAL','IN_PROGRESS',5,3),

    ('Dashboard loads too slowly',
     'Initial load exceeds 12 seconds on production',
     'HIGH','OPEN',1,6),

    ('UI misalignment in settings page',
     'Buttons overlap in Safari browser',
     'MEDIUM','TESTING',4,7),

    ('Search results not filtered correctly',
     'Status filter does not update grid results',
     'HIGH','IN_PROGRESS',5,2),

    ('File upload crashes backend',
     'Large files cause 500 error in upload service',
     'CRITICAL','OPEN',8,10),

    ('Notification badge stuck at zero',
     'Unread counter does not refresh after read',
     'LOW','DONE',11,12),

    ('Dark mode text invisible',
     'Text blends into background in dark theme',
     'MEDIUM','DONE',4,6),

    ('Pagination duplicates records',
     'Last page shows repeated items',
     'MEDIUM','IN_PROGRESS',9,7),

    ('Session timeout too aggressive',
     'Users logged out after 2 minutes idle',
     'HIGH','OPEN',5,2),

    ('OAuth login fails intermittently',
     'Google login throws random exceptions',
     'CRITICAL','OPEN',10,19),

    ('Memory leak in backend service',
     'RAM usage grows continuously under load',
     'CRITICAL','OPEN',1,10),

    ('Incorrect timezone conversion',
     'Displayed time is always UTC instead of local',
     'MEDIUM','TESTING',12,14),

    ('Broken footer link',
     'Privacy policy returns 404 error',
     'LOW','DONE',6,15),

    ('Graph chart not rendering',
     'Analytics page shows blank chart component',
     'HIGH','TESTING',7,16),

    ('Export CSV fails for large datasets',
     'Server throws timeout exception',
     'CRITICAL','IN_PROGRESS',3,13),

    ('User avatar upload slow',
     'Image upload takes more than 20 seconds',
     'MEDIUM','OPEN',8,17),

    ('Settings not saved after refresh',
     'User preferences reset after reload',
     'HIGH','IN_PROGRESS',9,18),

    ('Role permission bug',
     'QA users can delete bugs accidentally',
     'CRITICAL','OPEN',14,23),

    ('Search performance degraded',
     'Query execution time increases under load',
     'HIGH','TESTING',11,20),

    ('Language switch resets session',
     'Changing locale logs out user',
     'MEDIUM','OPEN',12,21),

    ('Duplicate email notifications',
     'Users receive multiple identical emails',
     'LOW','DONE',13,22),

    ('API returns intermittent 500 error',
     'GET /api/users randomly fails',
     'CRITICAL','OPEN',2,8),

    ('UI freezes on bug list',
     'Grid becomes unresponsive after filtering',
     'HIGH','IN_PROGRESS',5,3),

    ('Comment section not updating',
     'New comments do not appear until refresh',
     'MEDIUM','TESTING',4,6),

    ('Assignee dropdown empty',
     'No users shown in assignment selector',
     'HIGH','OPEN',1,2),

    ('Bug status not persisting',
     'Status resets after update',
     'CRITICAL','IN_PROGRESS',9,10),

    ('Mobile layout broken on iOS',
     'Buttons overflow screen width',
     'MEDIUM','OPEN',8,7),

    ('Search index not updated',
     'New bugs not searchable immediately',
     'HIGH','TESTING',3,6);


INSERT INTO bug_comments (bug_id, user_id, text)
VALUES

-- LOGIN BUG
(1,2,'Reproduced on Chrome 122'),
(1,4,'QA confirmed issue on Windows as well'),
(1,3,'Investigating frontend handler'),
(1,2,'Found JS error in console'),

-- PASSWORD RESET
(2,3,'SMTP logs show timeout'),
(2,5,'QA cannot receive emails either'),
(2,6,'Possible misconfiguration in mail service'),
(2,3,'Fix deployed to staging'),

-- DASHBOARD
(3,6,'Added caching layer'),
(3,7,'Still slow on production dataset'),
(3,2,'Profiling CPU usage now'),

-- UI ISSUE
(4,7,'Safari CSS bug confirmed'),
(4,4,'QA verified layout shift'),
(4,7,'Fix pushed to branch fix/ui'),

-- SEARCH FILTER
(5,2,'Refactoring filter logic'),
(5,3,'Frontend not sending correct query param'),
(5,2,'Fixed mapping issue'),

-- UPLOAD CRASH
(6,10,'Stacktrace points to memory overflow'),
(6,8,'Reproduced with 50MB files'),
(6,10,'Added streaming upload fix'),

-- NOTIFICATION
(7,12,'Badge update event missing'),
(7,11,'Working as expected after patch'),

-- DARK MODE
(8,6,'Adjusted contrast ratios'),
(8,4,'QA approved fix'),

-- PAGINATION
(9,7,'Duplicate SQL offset issue found'),
(9,9,'Fix deployed to test env'),

-- SESSION TIMEOUT
(10,2,'Auth token expiry misconfigured'),
(10,5,'QA confirms premature logout'),
(10,2,'Increased TTL to 30 minutes'),

-- OAUTH
(11,19,'Google callback failing intermittently'),
(11,10,'External API latency spikes'),
(11,19,'Retry mechanism added'),

-- MEMORY LEAK
(12,10,'Heap dump analysis in progress'),
(12,1,'Service grows 200MB per hour'),
(12,10,'Found unclosed streams'),

-- TIMEZONE
(13,14,'Using UTC conversion everywhere'),
(13,12,'Fix requires frontend update'),

-- FOOTER
(14,15,'Broken link replaced'),
(14,6,'QA verified fix'),

-- CHART
(15,16,'Library upgrade required'),
(15,7,'Still blank on Safari'),

-- EXPORT CSV
(16,13,'Large dataset timeout confirmed'),
(16,3,'Streaming export implemented'),

-- AVATAR UPLOAD
(17,17,'Image compression added'),
(17,8,'Still slow on mobile'),

-- SETTINGS
(18,18,'DB commit missing'),
(18,9,'Fixed transaction rollback'),

-- ROLE BUG
(19,23,'Critical security issue reproduced'),
(19,14,'Fix requires role validation layer'),

-- SEARCH PERFORMANCE
(20,20,'Index missing on status column'),
(20,11,'Query optimized'),

-- LANGUAGE SWITCH
(21,21,'Session invalidation bug'),
(21,12,'Fixed locale handler'),

-- EMAIL DUPLICATION
(22,22,'Duplicate trigger found'),
(22,13,'Removed redundant listener'),

-- API ERROR
(23,8,'Null pointer in user service'),
(23,2,'Retry logic added'),

-- UI FREEZE
(24,3,'Grid re-render loop detected'),
(24,5,'Fixed state update issue'),

-- COMMENTS NOT UPDATING
(25,6,'WebSocket missing event emit'),
(25,4,'Fixed push update'),

-- ASSIGNEE DROPDOWN
(26,2,'User query filtering broken'),
(26,1,'Fix applied'),

-- STATUS RESET
(27,10,'Transaction not committed'),
(27,9,'Resolved persistence issue'),

-- MOBILE LAYOUT
(28,7,'Flexbox overflow issue'),
(28,4,'QA confirmed fix'),

-- SEARCH INDEX
(29,6,'Index refresh job missing'),
(29,3,'Added scheduled reindex');


SELECT * FROM bugs;


