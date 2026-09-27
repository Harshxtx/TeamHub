# TeamHub

TeamHub is a college team-building platform that helps students find teammates for hackathons, college projects, and other collaborative activities.

Students can create profiles, add technical skills, discover teams, view team requirements, receive skill-based recommendations, and send requests to join teams.

---

## Features

### Authentication & Authorization

* User registration
* User login
* JWT-based authentication
* BCrypt password hashing
* Role-based authorization
* Student and Admin roles
* Protected API endpoints
* Automatic Admin account creation from environment variables

### User Profiles

Users can create and manage their profiles with:

* Name
* Email
* College
* Course
* Branch
* Section
* Roll number
* Bio
* Technical skills

Users can also:

* View their own profile
* Update their profile
* View other users' profiles
* Add predefined skills
* Create custom skills

Passwords are never returned in user responses.

---

## Team Management

Users can:

* Create a team
* Set a team name
* Add a description
* Set the maximum team size
* Add team requirements
* View team details
* View team members
* View member profiles
* Update their team
* Delete their team

Team leaders can:

* Manage team information
* Add/update/delete requirements
* Accept or reject join requests
* Remove team members

Team members can:

* View their team
* Leave a team

A team leader cannot leave their own team directly.

---

## Team Requirements

Teams can specify what kind of members they are looking for.

Examples:

```text
Backend
Frontend
AI/ML
Deployment
Testing
React
Java
Docker
```

Requirements are displayed when discovering teams so users can understand what each team needs.

---

## Skill-Based Team Recommendations

TeamHub recommends teams based on the user's skills and the requirements of available teams.

The recommendation system supports skill categories.

### Backend

Examples include:

* Java
* Python
* Node.js
* Spring Boot
* Express.js
* Django
* Flask
* C#
* .NET
* PHP

### Frontend

Examples include:

* HTML/CSS
* JavaScript
* TypeScript
* React
* Angular
* Vue.js
* Next.js

### AI/ML

Examples include:

* Python
* Machine Learning
* TensorFlow
* PyTorch
* Scikit-learn
* Deep Learning
* NLP
* Computer Vision

### Other Categories

The matching system also supports categories related to:

* Database
* Deployment
* DevOps
* Testing

A skill can belong to more than one category when appropriate.

For example:

```text
Python
   ├── Backend
   └── AI/ML
```

Therefore, a user with Python can be considered for teams looking for Backend or AI/ML skills.

### Matching Visualization

When viewing a recommended team, requirements that match the user's skills are highlighted in **green**.

For example:

```text
Looking for:

Backend     🟢
Frontend    🟢
AI/ML       🟢
Docker      ⚪
```

This makes it easier for users to understand why a team was recommended.

---

## Team Discovery

Users can discover teams through:

* Team name
* Team description
* Team requirements
* Skill-related searches

Team cards display:

* Team name
* Description
* Member count
* Team capacity
* Team requirements
* Matching requirements

A user's own team is excluded from team discovery and recommendations.

---

## Join Requests

Students can send requests to join teams.

### Requester

A requester can:

* Send a join request
* View sent requests
* See request status
* View the team
* Remove a request from their history

Request statuses include:

```text
PENDING
ACCEPTED
REJECTED
```

### Team Leader

The team leader can:

* View incoming pending requests
* View the applicant's profile
* Accept a request
* Reject a request

When a request is accepted, the user becomes a team member.

Team capacity is checked before accepting a request.

---

# Admin System

TeamHub includes an Admin role for platform-level management.

The Admin is separate from normal team leadership.

## Admin Account

The initial Admin account is created using environment variables.

Example:

```env
ADMIN_EMAIL=admin@teamhub.com
ADMIN_PASSWORD=your_admin_password
```

Do not commit the real Admin password to GitHub.

The password is stored using BCrypt hashing.

---

## Admin Capabilities

### User Management

Admin can:

* View all users
* Edit users
* Change user roles
* Delete student accounts

For safety:

* An Admin cannot delete itself.
* An Admin cannot delete another Admin account.

### Team Management

Admin can:

* View all teams
* Edit team information
* Change team size
* Update team description
* Delete teams

Deleting a team also cleans up its related:

* Team members
* Team requirements
* Join requests

---

## Admin Security

Admin endpoints are protected using Spring Security.

```text
/admin/**
```

requires:

```text
ROLE_ADMIN
```

Normal students cannot access Admin APIs.

The Admin dashboard is also only available to authenticated Admin users.

---

## Technology Stack

### Backend

* Java 26
* Spring Boot
* Spring Data JPA
* Spring Security
* JWT
* MySQL
* Lombok

### Frontend

* React
* Vite
* Axios
* React Router

### Other

* Docker
* Docker Compose
* Git / GitHub

# Project Structure

```text
TeamHub/
│
├── teamhub/
│   ├── src/
│   ├── pom.xml
│   ├── Dockerfile
│   └── docker-compose.yml
│
├── teamhub-frontend/
│   ├── src/
│   ├── package.json
│   └── package-lock.json
│
├── .env.example
├── .gitignore
└── README.md
```


## Run Locally

### 1. Clone the repository

```bash
git clone <your-github-repository-url>
cd TeamHub
```

### 2. Configure environment variables

Create a `.env` file in the project root:

```env
MYSQL_ROOT_PASSWORD=your_mysql_password
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_jwt_secret

ADMIN_EMAIL=your_admin_email
ADMIN_PASSWORD=your_admin_password
```

Do not commit `.env` to GitHub.

### 3. Start the backend

```bash
cd teamhub
docker compose --env-file ../.env up --build
```

Backend:

```text
http://localhost:8080
```

### 4. Start the frontend

Open another terminal:

```bash
cd teamhub-frontend
npm install
npm run dev
```

Frontend:

```text
http://localhost:5173
```

---

# API Overview

## Authentication

```text
POST /auth/login
```

## Users

```text
POST /users
GET  /users
GET  /users/{id}
PUT  /users/{id}
```

## Skills

```text
GET  /skills
POST /skills
```

## Teams

```text
GET    /teams
POST   /teams
GET    /teams/{id}
PUT    /teams/{id}
DELETE /teams/{id}
GET    /my-team
```

## Team Members

```text
GET    /teams/{teamId}/members
DELETE /teams/{teamId}/members/{userId}
```

## Team Requirements

```text
GET    /teams/{teamId}/requirements
POST   /team-requirements
PUT    /team-requirements/{id}
DELETE /team-requirements/{id}
```

## Join Requests

```text
POST   /join-requests
GET    /join-requests/my
GET    /teams/{teamId}/join-requests
PUT    /join-requests/{id}/accept
PUT    /join-requests/{id}/reject
DELETE /join-requests/{id}
```

## Admin

Admin APIs are available under:

```text
/admin/**
```

These endpoints require:

```text
ROLE_ADMIN
```

They provide platform-level user and team management.

---

# Database

TeamHub uses MySQL.

Default database:

```text
teamhub
```

Spring Data JPA and Hibernate are used for database access and entity management.

During development, Hibernate is configured to update the database schema automatically.

---

# Security

TeamHub uses:

* Spring Security
* JWT authentication
* BCrypt password hashing
* Role-based authorization
* Protected Admin endpoints
* CORS configuration
* Environment variables for sensitive configuration

Sensitive values such as passwords and JWT secrets should never be committed to the repository.

---

# Application Flow

```text
                    TeamHub
                       │
          ┌────────────┴────────────┐
          │                         │
       Student                    Admin
          │                         │
          ↓                         ↓
     Profile & Skills          User Management
          │                   Team Management
          ↓
     Team Discovery
          │
          ↓
    Recommendations
          │
          ↓
     Join Request
          │
          ↓
    Team Leader
          │
       ┌──┴──┐
       ↓     ↓
    Accept  Reject
       │
       ↓
   Team Member
       │
       ↓
    Leave Team
```

---

## Future Improvements

* Real-time team chat
* Notifications
* Production deployment
* Further improvements to team matching

---

# Author

Developed as a college project to learn and apply:

* Spring Boot
* REST API development
* Spring Data JPA
* Spring Security
* JWT authentication
* MySQL
* React
* Docker
* Full-stack application development
* Git and GitHub
