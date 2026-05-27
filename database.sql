DROP DATABASE IF EXISTS vaadin;
CREATE DATABASE vaadin;
USE vaadin;

-- =====================================================
-- ROLES
-- =====================================================
CREATE TABLE roles (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(50) NOT NULL UNIQUE
);

INSERT INTO roles(name) VALUES
                            ('DEV'),
                            ('QA'),
                            ('MANAGER'),
                            ('TEAM_LEAD');

-- =====================================================
-- TEAMS
-- =====================================================
CREATE TABLE teams (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(100) NOT NULL UNIQUE,
                       team_lead_id BIGINT NULL
);

-- =====================================================
-- USERS
-- =====================================================
CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(100) NOT NULL UNIQUE,
                       role_id BIGINT NOT NULL,
                       team_id BIGINT,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                       FOREIGN KEY (role_id) REFERENCES roles(id),
                       FOREIGN KEY (team_id) REFERENCES teams(id)
);

ALTER TABLE teams
    ADD CONSTRAINT fk_team_lead
        FOREIGN KEY (team_lead_id) REFERENCES users(id);

-- =====================================================
-- BUGS
-- =====================================================
CREATE TABLE bugs (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,

                      title VARCHAR(200) NOT NULL,
                      description TEXT,

                      severity ENUM('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL,
                      status ENUM('OPEN','IN_PROGRESS','TESTING','DONE') NOT NULL,

                      reporter_id BIGINT,
                      reporter_name VARCHAR(100),

                      assignee_id BIGINT,
                      team_id BIGINT,

                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                      updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                          ON UPDATE CURRENT_TIMESTAMP,

                      FOREIGN KEY (reporter_id) REFERENCES users(id),
                      FOREIGN KEY (assignee_id) REFERENCES users(id),
                      FOREIGN KEY (team_id) REFERENCES teams(id)
);

-- =====================================================
-- COMMENTS
-- =====================================================
CREATE TABLE bug_comments (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,

                              bug_id BIGINT NOT NULL,
                              user_id BIGINT NOT NULL,

                              text TEXT NOT NULL,

                              created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                              FOREIGN KEY (bug_id)
                                  REFERENCES bugs(id)
                                  ON DELETE CASCADE,

                              FOREIGN KEY (user_id)
                                  REFERENCES users(id)
);

-- =====================================================
-- TASKS
-- =====================================================
CREATE TABLE tasks (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,

                       bug_id BIGINT NOT NULL,

                       title VARCHAR(200) NOT NULL,
                       description VARCHAR(500),

                       completed BOOLEAN DEFAULT FALSE,

                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                       FOREIGN KEY (bug_id)
                           REFERENCES bugs(id)
                           ON DELETE CASCADE
);

-- =====================================================
-- USERS
-- =====================================================
INSERT INTO users(username, role_id) VALUES
                                         ('Alice',4),
                                         ('Bob',1),
                                         ('Charlie',1),
                                         ('Diana',2),
                                         ('Ethan',2),

                                         ('Frank',1),
                                         ('Grace',4),
                                         ('Henry',1),
                                         ('Irene',2),
                                         ('Jack',1),

                                         ('Karen',4),
                                         ('Leo',1),
                                         ('Mona',2),
                                         ('Nathan',1),
                                         ('Olivia',2),

                                         ('Paul',1),
                                         ('Quentin',1),
                                         ('Rachel',4),
                                         ('Steve',2),
                                         ('Tom',1),

                                         ('Uma',1),
                                         ('Victor',2),
                                         ('Wendy',1),
                                         ('Xavier',1),
                                         ('Yuki',2),

                                         ('Zane',1),
                                         ('Emma',2),
                                         ('Noah',1),
                                         ('Liam',1),
                                         ('Sophia',2),

                                         ('Lucas',1),
                                         ('Mia',1);


INSERT INTO users(username, role_id)
VALUES ('Manager', 3);
-- =====================================================
-- TEAMS
-- =====================================================
INSERT INTO teams(name, team_lead_id) VALUES
                                          ('Frontend',1),
                                          ('Backend',7),
                                          ('QA',11),
                                          ('Platform',18),
                                          ('Mobile',21),
                                          ('DevOps',24);

-- =====================================================
-- ASSIGN USERS TO TEAMS
-- =====================================================

UPDATE users SET team_id = 1 WHERE id IN (1,2,3,4,5);
UPDATE users SET team_id = 2 WHERE id IN (6,7,8,9,10);
UPDATE users SET team_id = 3 WHERE id IN (11,12,13,14,15);
UPDATE users SET team_id = 4 WHERE id IN (16,17,18,19,20);
UPDATE users SET team_id = 5 WHERE id IN (21,22,23,24,25);
UPDATE users SET team_id = 6 WHERE id IN (26,27,28,29,30,31,32);

-- =====================================================
-- BUGS
-- =====================================================
INSERT INTO bugs
(title, description, severity, status, reporter_id, reporter_name, assignee_id, team_id)
VALUES

    ('Login button not working','Button click does nothing','CRITICAL','OPEN',4,'Diana',2,1),
    ('Header overlaps content','Responsive issue on tablets','MEDIUM','IN_PROGRESS',5,'Ethan',3,1),
    ('Dark mode text invisible','CSS variables broken','HIGH','TESTING',4,'Diana',2,1),
    ('Profile save returns 500','NullPointerException during save','HIGH','OPEN',2,'Bob',6,2),
    ('Slow API response','Requests take more than 5 seconds','HIGH','IN_PROGRESS',1,'Alice',6,2),
    ('Memory leak detected','Heap usage continuously increases','CRITICAL','OPEN',1,'Alice',6,2),
    ('Session timeout too short','Users logged out after 2 minutes','LOW','OPEN',9,'Irene',6,2),
    ('Search crash on empty query','Backend throws exception','MEDIUM','DONE',3,'Charlie',2,1),
    ('Notifications not sent','SMTP integration broken','HIGH','OPEN',9,'Irene',7,2),
    ('File upload fails','Files larger than 20MB rejected','HIGH','TESTING',13,'Mona',6,2),

    ('Pagination broken','Page index incorrect','MEDIUM','OPEN',20,'Tom',7,4),
    ('Dashboard flickers','Infinite rerender loop','LOW','OPEN',5,'Ethan',2,1),
    ('Chart not rendering','Library initialization issue','MEDIUM','OPEN',20,'Tom',2,1),
    ('API authentication fails','JWT token invalidated incorrectly','HIGH','OPEN',2,'Bob',6,2),
    ('Logout redirect broken','Redirect loop appears','LOW','DONE',4,'Diana',2,1),
    ('iOS layout issue','Buttons overflow container','MEDIUM','OPEN',8,'Henry',21,5),
    ('Android application crash','Crash after login','HIGH','OPEN',8,'Henry',21,5),
    ('CI pipeline fails','GitHub Actions failure','HIGH','OPEN',18,'Rachel',16,4),
    ('Deployment stuck','Kubernetes pod never becomes ready','CRITICAL','IN_PROGRESS',18,'Rachel',16,4),
    ('Logs missing in production','ELK stack issue','LOW','OPEN',14,'Nathan',16,4),

    ('Filtering returns wrong data','Incorrect query conditions','MEDIUM','TESTING',5,'Ethan',2,1),
    ('Sorting order incorrect','Descending order broken','LOW','OPEN',5,'Ethan',2,1),
    ('Cache not applied','Redis cache misses','MEDIUM','OPEN',1,'Alice',6,2),
    ('Password reset email missing','Mail service timeout','HIGH','OPEN',9,'Irene',7,2),
    ('User validation bug','Frontend validation mismatch','MEDIUM','OPEN',2,'Bob',6,2),

    ('Mobile menu broken','Hamburger menu not clickable','LOW','OPEN',22,'Victor',23,5),
    ('Push notifications delayed','Firebase integration issue','MEDIUM','IN_PROGRESS',25,'Yuki',21,5),
    ('Database connection leak','Connections not closed','CRITICAL','OPEN',27,'Emma',28,6),
    ('Docker build failing','Incorrect Dockerfile path','HIGH','OPEN',27,'Emma',29,6),
    ('Metrics endpoint unavailable','Prometheus scrape fails','MEDIUM','OPEN',30,'Sophia',31,6),

    ('Accessibility issue','Missing aria-labels','LOW','OPEN',4,'Diana',3,1),
    ('Broken sidebar links','Navigation mismatch','LOW','DONE',5,'Ethan',2,1),
    ('Export CSV fails','Encoding issue detected','MEDIUM','OPEN',13,'Mona',14,3),
    ('Import CSV broken','Validation parser failure','HIGH','IN_PROGRESS',15,'Olivia',14,3),
    ('QA report generation fails','Template missing','MEDIUM','OPEN',19,'Steve',12,3),

    ('Image compression issue','Uploaded image quality too low','LOW','OPEN',22,'Victor',23,5),
    ('Refresh token expired','Security policy issue','HIGH','OPEN',9,'Irene',6,2),
    ('Thread deadlock','Concurrent access issue','CRITICAL','OPEN',27,'Emma',28,6),
    ('Audit logs duplicated','Duplicate insertions detected','MEDIUM','TESTING',18,'Rachel',31,6),
    ('Theme switching lag','CSS transition freeze','LOW','OPEN',4,'Diana',3,1);

-- =====================================================
-- TASKS
-- =====================================================

INSERT INTO tasks(bug_id,title,description,completed) VALUES

                                                          (1,'Fix click listener','Check frontend event binding',false),
                                                          (1,'Add integration test','Verify login button flow',false),

                                                          (2,'Fix responsive styles','Adjust tablet breakpoints',false),
                                                          (2,'Test Safari','Verify layout rendering',true),

                                                          (3,'Fix CSS variables','Restore contrast colors',false),
                                                          (3,'Add dark mode tests','Validate all themes',false),

                                                          (4,'Handle null values','Prevent NullPointerException',false),
                                                          (4,'Add logging','Improve debugging',true),

                                                          (5,'Optimize SQL','Add indexes to queries',true),
                                                          (5,'Profile API','Analyze slow endpoints',false),

                                                          (6,'Generate heap dump','Inspect retained objects',false),
                                                          (6,'Check singleton beans','Possible memory retention',false),

                                                          (7,'Increase timeout','Update security config',true),
                                                          (7,'Verify session policy','Test expiration logic',false),

                                                          (8,'Handle empty input','Prevent invalid query',true),
                                                          (8,'Add unit test','Verify empty search',true),

                                                          (9,'Fix SMTP settings','Update mail server config',false),
                                                          (9,'Retry failed emails','Implement retry logic',false),

                                                          (10,'Increase upload size','Support larger files',true),
                                                          (10,'Validate file types','Restrict invalid uploads',false),

                                                          (11,'Fix offset logic','Correct pagination query',false),
                                                          (11,'Add pagination tests','Verify navigation',false),

                                                          (12,'Fix rerender issue','Prevent recursive updates',false),
                                                          (12,'Optimize refresh logic','Reduce unnecessary renders',false),

                                                          (13,'Reinitialize charts','Fix chart lifecycle',false),
                                                          (13,'Update chart library','Upgrade dependency',true),

                                                          (14,'Validate JWT','Fix expiration handling',false),
                                                          (14,'Update auth filter','Improve security flow',false),

                                                          (15,'Fix redirect logic','Prevent redirect loops',true),
                                                          (15,'Add logout tests','Verify session cleanup',true),

                                                          (16,'Fix iOS CSS','Adjust flex layout',false),
                                                          (16,'Test iPhone devices','Cross-device validation',false),

                                                          (17,'Analyze crash logs','Check Android stacktrace',false),
                                                          (17,'Fix lifecycle issue','Handle activity restore',false),

                                                          (18,'Update workflow file','Fix CI YAML',false),
                                                          (18,'Check environment vars','Missing secrets',false),

                                                          (19,'Inspect Kubernetes config','Review readiness probes',false),
                                                          (19,'Restart deployment','Check cluster state',true),

                                                          (20,'Restore log pipeline','Fix ELK forwarding',false),
                                                          (20,'Verify log retention','Check storage policy',false),

                                                          (21,'Fix backend filter','Correct query conditions',true),
                                                          (21,'Add filter tests','Validate filtering logic',false),

                                                          (22,'Fix sorting comparator','Correct ordering logic',false),
                                                          (22,'Add sorting tests','Verify asc/desc sorting',false),

                                                          (23,'Configure Redis','Enable cache storage',false),
                                                          (23,'Monitor cache hits','Add metrics',false),

                                                          (24,'Fix mail timeout','Improve email delivery',false),
                                                          (24,'Add retry policy','Prevent failed resets',false),

                                                          (25,'Fix validation','Align frontend/backend rules',false),
                                                          (25,'Add validation tests','Verify all cases',false);

-- =====================================================
-- COMMENTS
-- =====================================================

INSERT INTO bug_comments(bug_id,user_id,text) VALUES

                                                  (1,2,'Issue reproduced on Chrome'),
                                                  (1,4,'Edge browser affected too'),
                                                  (1,3,'Frontend event not triggered'),

                                                  (2,5,'Tablet layout completely broken'),
                                                  (2,2,'Fix already in progress'),

                                                  (3,2,'Dark mode variables missing'),
                                                  (3,4,'Issue visible on Firefox'),

                                                  (4,6,'Found stacktrace in logs'),
                                                  (4,2,'Working on backend validation'),

                                                  (5,6,'SQL query optimized'),
                                                  (5,1,'Performance improved slightly'),
                                                  (5,10,'Need load testing'),

                                                  (6,6,'Heap dump generated'),
                                                  (6,7,'Potential singleton issue'),

                                                  (7,9,'Users complaining frequently'),
                                                  (7,6,'Security timeout config too strict'),

                                                  (8,2,'Crash fixed locally'),
                                                  (8,3,'Needs QA verification'),

                                                  (9,7,'SMTP issue confirmed'),
                                                  (9,10,'Email retries failing'),

                                                  (10,6,'Upload limit increased'),
                                                  (10,13,'Need frontend validation'),

                                                  (11,7,'Pagination logic incorrect'),
                                                  (11,16,'Backend query issue'),

                                                  (12,2,'Infinite rerender reproduced'),
                                                  (12,5,'Looks related to state updates'),

                                                  (13,2,'Chart library outdated'),
                                                  (13,20,'Issue visible on dashboard'),

                                                  (14,6,'JWT validation failing'),
                                                  (14,9,'Token expiration incorrect'),

                                                  (15,2,'Redirect issue fixed'),
                                                  (15,4,'Verified on staging'),

                                                  (16,21,'iOS Safari issue confirmed'),
                                                  (16,22,'CSS overflow reproduced'),

                                                  (17,21,'Crash logs uploaded'),
                                                  (17,25,'Android 14 affected'),

                                                  (18,16,'CI pipeline broken after merge'),
                                                  (18,18,'Environment variables missing'),

                                                  (19,16,'Kubernetes pod stuck'),
                                                  (19,18,'Cluster resources low'),

                                                  (20,16,'No logs in Kibana'),
                                                  (20,14,'ELK ingestion issue'),

                                                  (21,2,'Filters working now'),
                                                  (21,5,'Needs additional testing'),

                                                  (22,2,'Sorting still broken'),
                                                  (22,3,'Comparator issue identified'),

                                                  (23,6,'Redis cache connected'),
                                                  (23,1,'Cache hit ratio improved'),

                                                  (24,7,'Reset email delayed'),
                                                  (24,9,'Timeout issue reproduced'),

                                                  (25,6,'Validation mismatch fixed'),
                                                  (25,2,'Frontend rules updated'),

                                                  (28,28,'Connection leak reproduced'),
                                                  (28,27,'Investigating datasource config'),

                                                  (38,28,'Deadlock found in logs'),
                                                  (38,31,'Concurrent transactions overlap'),

                                                  (39,31,'Duplicate logs appear randomly'),
                                                  (39,18,'Audit trigger may be duplicated');

-- =====================================================
-- TEST QUERY
-- =====================================================

SELECT
    b.id,
    b.title,
    b.status,
    b.severity,
    reporter.username AS reporter,
    assignee.username AS assignee,
    t.name AS team
FROM bugs b
         LEFT JOIN users reporter ON b.reporter_id = reporter.id
         LEFT JOIN users assignee ON b.assignee_id = assignee.id
         LEFT JOIN teams t ON b.team_id = t.id
ORDER BY b.id;