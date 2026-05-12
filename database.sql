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