
# College Fest Registration System

A Java-based College Fest Registration System developed using Java, JavaFX, JDBC and MySQL.

## Features

### Participant
- Create a new account and log in.
- View all available fest events.
- Register for events.
- View personal event registrations.
- Register for group events by creating a team.
- Add team members with their individual details.
- View personal individual and group registrations.

### Admin
- Secure admin login.
- Add and manage fest events.
- View participant details.
- Manage volunteers.
- View event registrations.
- View individual registrations separately.
- View group registrations with complete team member details.

## Technologies Used
- Java
- JavaFX
- JDBC
- MySQL
- MySQL Connector/J

## Database
Database name: college_fest

Main tables:
- fest_events
- participants
- participant_accounts
- admin_accounts
- volunteers

## How to Run
1. Install JDK and JavaFX.
2. Install MySQL Server.
3. Create the college_fest database and required tables.
4. Set the COLLEGE_DB_PASSWORD environment variable in Windows with your MySQL password.
5. Add MySQL Connector/J to the lib folder.
6. Compile and run FestApp.java.

## Developer
College Fest Registration System

## Database Tables
- `fest_events` – Stores event details and registration limits.
- `participants` – Stores individual event registrations.
- `participant_accounts` – Stores participant login accounts.
- `admin_accounts` – Stores admin login accounts.
- `volunteers` – Stores volunteer details.
- `group_teams` – Stores group team information.
- `group_team_members` – Stores group member details.