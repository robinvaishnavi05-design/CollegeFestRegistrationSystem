
CREATE DATABASE IF NOT EXISTS college_fest;
USE college_fest;

CREATE TABLE IF NOT EXISTS fest_events (
    event_id INT AUTO_INCREMENT PRIMARY KEY,
    event_name VARCHAR(100) NOT NULL,
    event_date DATE NOT NULL,
    event_time TIME NOT NULL,
    venue VARCHAR(150) NOT NULL,
    max_participants INT
);

CREATE TABLE IF NOT EXISTS participant_accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    participant_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(10) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS admin_accounts (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    admin_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS participants (
    participant_id INT AUTO_INCREMENT PRIMARY KEY,
    participant_name VARCHAR(100),
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(10),
    event_id INT,
    FOREIGN KEY (event_id) REFERENCES fest_events(event_id)
);

CREATE TABLE IF NOT EXISTS volunteers (
    volunteer_id INT AUTO_INCREMENT PRIMARY KEY,
    volunteer_name VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(10),
    assigned_event_id INT,
    FOREIGN KEY (assigned_event_id) REFERENCES fest_events(event_id)
);
-- GROUP REGISTRATION UPDATE

ALTER TABLE fest_events
ADD COLUMN event_type VARCHAR(20) NOT NULL DEFAULT 'INDIVIDUAL',
ADD COLUMN min_team_size INT DEFAULT 2,
ADD COLUMN max_team_size INT DEFAULT 4;

UPDATE fest_events
SET event_type = 'GROUP',
    min_team_size = 2,
    max_team_size = 4
WHERE event_name = 'TRESSURE HUNT';

CREATE TABLE group_teams (
    team_id INT AUTO_INCREMENT PRIMARY KEY,
    team_name VARCHAR(100) NOT NULL,
    event_id INT NOT NULL,
    leader_email VARCHAR(100) NOT NULL,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (event_id, team_name),
    FOREIGN KEY (event_id)
        REFERENCES fest_events(event_id)
);

CREATE TABLE group_team_members (
    member_id INT AUTO_INCREMENT PRIMARY KEY,
    team_id INT NOT NULL,
    participant_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(10) NOT NULL,
    member_role VARCHAR(10) NOT NULL,
    FOREIGN KEY (team_id)
        REFERENCES group_teams(team_id)
        ON DELETE CASCADE
);
-- Add maximum team limit for group events
ALTER TABLE fest_events
ADD COLUMN max_teams INT DEFAULT NULL;

UPDATE fest_events
SET max_teams = 20
WHERE event_type = 'GROUP';


