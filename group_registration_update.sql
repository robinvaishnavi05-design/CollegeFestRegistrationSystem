
USE college_fest;

-- Add event type and team-size limits
ALTER TABLE fest_events
ADD COLUMN event_type VARCHAR(20) NOT NULL DEFAULT 'INDIVIDUAL',
ADD COLUMN min_team_size INT DEFAULT 2,
ADD COLUMN max_team_size INT DEFAULT 4;

-- Store group team details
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

-- Store every team member's details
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
