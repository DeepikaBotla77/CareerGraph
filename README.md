# Student Career Network

> A graph-powered student career recommendation platform built with Spring Boot and CognoDB.

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![CognoDB](https://img.shields.io/badge/CognoDB-openCypher-blue.svg)](https://cognodb.cloud)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## Overview

**Student Career Network** is a full-stack web application that helps students navigate their career journey using a graph database. It answers relationship-heavy questions that are natural to express in a graph but complex in a relational database:

- Which jobs match my skills?
- What skills am I missing for my target job?
- Which courses can teach me those missing skills?
- What jobs are my peers pursuing (and what can I learn from them)?
- Who are the relevant mentors in my career area?

---

## Problem Statement

Students often graduate with skills that only partially match the job market. They face these challenges:

1. **Skill-to-job mapping** — Which of my skills are relevant to which jobs?
2. **Gap analysis** — What's missing between my profile and my dream job?
3. **Learning path** — Which courses should I take next?
4. **Network discovery** — What opportunities do my peers know about that I don't?
5. **Mentor access** — Which professionals can guide me?

These questions all depend on **traversing relationships** — not filtering tables.

---

## Why a Graph Database?

Career recommendations are fundamentally a **graph problem**.

### The Relationships

```
Student ──HAS_SKILL──▶ Skill ◀──REQUIRES_SKILL── Job ◀──OFFERS── Company
   │                     ▲                                           │
   │               TEACHES│                                    WORKS_AT│
   │                     │                                           ▼
   └──ENROLLED_IN──▶ Course                              Mentor ◀──── ┘
   └──MENTORED_BY──▶ Mentor
   └──FOLLOWS──────▶ Student
   └──INTERESTED_IN▶ Job
```

### Multi-hop Traversal Example

**Job recommendations** for a student (3-hop traversal):
```cypher
MATCH (s:Student {id: $studentId})
      -[:HAS_SKILL]→(skill:Skill)
      ←[:REQUIRES_SKILL]-(job:Job)
      ←[:OFFERS]-(company:Company)
RETURN job, company, count(skill) AS matchingSkills
ORDER BY matchingSkills DESC
```

In a **relational database**, this requires:
```sql
SELECT j.title, c.name, COUNT(ss.skill_id) AS matching
FROM students s
JOIN student_skills ss ON s.id = ss.student_id
JOIN job_skills js ON ss.skill_id = js.skill_id
JOIN jobs j ON js.job_id = j.id
JOIN companies c ON j.company_id = c.id
WHERE s.id = ?
GROUP BY j.id, c.id
ORDER BY matching DESC;
```

The graph version is more readable, more natural, and scales better as relationships grow.

### The Awkward SQL Query (Peer Network Discovery)

This query finds jobs relevant to skills that a student's peers have, which the student themselves doesn't yet have:

```cypher
MATCH (s:Student {id: $studentId})-[:FOLLOWS]->(peer:Student)
      -[:HAS_SKILL]->(skill:Skill)
      ←[:REQUIRES_SKILL]-(job:Job)
WHERE NOT (s)-[:HAS_SKILL]->(skill)
RETURN DISTINCT job.title, collect(DISTINCT peer.name) AS peers,
       collect(DISTINCT skill.name) AS newSkills
```

In SQL, this requires:
1. A self-join on `student_follows` to find peers
2. A join to `student_skills` filtered by peer IDs
3. A join to `job_skills`
4. A `NOT IN` or `NOT EXISTS` subquery to exclude skills the student already has
5. Aggregations across all these joins

The graph traversal is a single, readable query. The SQL version would likely be 5–8 joins across potentially millions of rows.

---

## Features

| Feature | Description |
|---|---|
| 📊 Dashboard | Stats overview with top skills and recent students |
| 👨‍🎓 Student Profiles | Browse, search, and view individual student data |
| 💼 Job Listings | All available jobs with level, location, and salary |
| 🎯 Job Recommendations | Multi-hop graph traversal: match student skills to jobs |
| 📉 Skill Gap Analysis | Missing skills + recommended courses for any student/job pair |
| 🌐 Network Discovery | Find jobs through your peer network (awkward in SQL) |
| 🕸️ Graph Explorer | Visualize the live career graph with Cytoscape.js |
| ⚡ REST API | Full JSON API for all features |
| 🌱 Seed Data | One-click realistic sample data loader |

---

## Architecture

```
Browser (HTML5, CSS3, JavaScript, Cytoscape.js)
    │
    │  HTTP/HTML + REST/JSON
    ▼
Spring Boot (Embedded Tomcat, port 8080)
    ├── MVC Controllers    (Thymeleaf pages)
    ├── REST Controllers   (/api/* JSON endpoints)
    ├── Services           (business logic, match % calculation)
    └── Repositories       (parameterized Cypher queries via Neo4j Driver)
    │
    │  Bolt Protocol (bolt+s://)
    ▼
CognoDB Cloud (openCypher graph database)
```

---

## Technology Stack

| Layer | Technology |
|---|---|
| Backend Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Graph Driver | Neo4j Java Driver 5.18 (official, direct) |
| Templating | Thymeleaf |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Graph Visualization | Cytoscape.js |
| Build Tool | Maven |
| Database | CognoDB Cloud (openCypher, Bolt protocol) |
| Deployment | Render.com (Docker) |
| Testing | JUnit 5, Mockito |

> **Important**: This project uses the **official Neo4j Java Driver directly** — not Spring Data Neo4j. This is a deliberate choice to demonstrate explicit graph database access via parameterized Cypher queries.

---

## Graph Data Model

```mermaid
graph TD
    Student -->|HAS_SKILL| Skill
    Student -->|ENROLLED_IN| Course
    Student -->|MENTORED_BY| Mentor
    Student -->|FOLLOWS| Student
    Student -->|INTERESTED_IN| Job
    Course -->|TEACHES| Skill
    Job -->|REQUIRES_SKILL| Skill
    Company -->|OFFERS| Job
    Mentor -->|WORKS_AT| Company
```

### Node Properties

| Node | Properties |
|---|---|
| Student | id, name, email, college, branch, graduationYear, location |
| Skill | id, name, category (Backend/Frontend/Database/DevOps/Cloud/Data Science) |
| Course | id, name, provider, level, duration |
| Job | id, title, level, location, salaryRange |
| Company | id, name, industry, location |
| Mentor | id, name, designation, company |

### Relationship Types

| Relationship | From → To | Meaning |
|---|---|---|
| HAS_SKILL | Student → Skill | Student has acquired this skill |
| ENROLLED_IN | Student → Course | Student is taking this course |
| INTERESTED_IN | Student → Job | Student bookmarked this job |
| MENTORED_BY | Student → Mentor | Student has this mentor |
| FOLLOWS | Student → Student | Peer network connection |
| TEACHES | Course → Skill | Course imparts this skill |
| REQUIRES_SKILL | Job → Skill | Skill required for the job |
| OFFERS | Company → Job | Company posts this job |
| WORKS_AT | Mentor → Company | Mentor is employed here |

---

## Important Cypher Queries

### Q1: Job Recommendations (2-hop traversal)

```cypher
MATCH (s:Student {id: $studentId})-[:HAS_SKILL]->(skill:Skill)<-[:REQUIRES_SKILL]-(job:Job)
RETURN job.title AS job, count(skill) AS matchingSkills
ORDER BY matchingSkills DESC
```

### Q2: Multi-hop Career Path (3-hop traversal)

```cypher
MATCH (s:Student {id: $studentId})-[:HAS_SKILL]->(skill:Skill)
      <-[:REQUIRES_SKILL]-(job:Job)<-[:OFFERS]-(company:Company)
WITH job, company, count(skill) AS matchingSkills, collect(skill.name) AS skills
RETURN job.title, company.name, matchingSkills, skills
ORDER BY matchingSkills DESC
```

### Q3: Skill Gap Analysis

```cypher
MATCH (s:Student {id: $studentId}), (j:Job {id: $jobId})
MATCH (j)-[:REQUIRES_SKILL]->(requiredSkill:Skill)
RETURN
  collect(CASE WHEN (s)-[:HAS_SKILL]->(requiredSkill) THEN requiredSkill.name END) AS matching,
  collect(CASE WHEN NOT (s)-[:HAS_SKILL]->(requiredSkill) THEN requiredSkill.name END) AS missing
```

### Q4: Network Job Discovery (Peer-based, awkward in SQL)

```cypher
MATCH (s:Student {id: $studentId})-[:FOLLOWS]->(peer:Student)
      -[:HAS_SKILL]->(skill:Skill)<-[:REQUIRES_SKILL]-(job:Job)
WHERE NOT (s)-[:HAS_SKILL]->(skill)
RETURN DISTINCT job.title, collect(DISTINCT peer.name) AS peers,
       collect(DISTINCT skill.name) AS newSkills
ORDER BY count(DISTINCT skill) DESC
```

---

## Project Structure

```
student-career-network/
├── src/main/java/com/wexa/careernetwork/
│   ├── config/          # Neo4j Driver + MVC configuration
│   ├── controller/      # MVC (Thymeleaf) + REST controllers
│   ├── service/         # Business logic
│   ├── repository/      # Parameterized Cypher queries (Neo4j Driver)
│   ├── model/           # Domain entities (Student, Job, Skill, etc.)
│   ├── dto/             # Data Transfer Objects
│   └── exception/       # Custom exceptions + GlobalExceptionHandler
├── src/main/resources/
│   ├── templates/       # Thymeleaf HTML templates
│   └── static/          # CSS, JavaScript
├── src/test/            # JUnit 5 + Mockito unit tests
├── database/
│   ├── schema.cypher    # Constraints + indexes
│   ├── seed.cypher      # Sample data
│   └── queries.cypher   # Important documented queries
├── screenshots/         # Application screenshots
├── Dockerfile           # Multi-stage Docker build
├── .env.example         # Environment variable template
└── INTERVIEW.md         # Interview preparation Q&A
```

---

## Prerequisites

- Java 17 or higher
- Maven 3.8+ (or use the included `mvnw` wrapper)
- A [CognoDB Cloud](https://app.cognodb.cloud) account with a free instance

---

## CognoDB Setup

1. Go to [https://app.cognodb.cloud](https://app.cognodb.cloud)
2. Create a free account
3. Create a new database instance
4. Save the provided `bolt+s://` URI and password (**shown only once!**)
5. Note: default username is `cognodb`

---

## Local Setup

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/student-career-network.git
cd student-career-network
```

### 2. Configure environment variables

```bash
cp .env.example .env
# Edit .env with your real CognoDB credentials
```

### 3. Set environment variables

**Windows (PowerShell):**
```powershell
$env:COGNODB_URI="bolt+s://your-instance.databases.cognodb.cloud"
$env:COGNODB_USERNAME="cognodb"
$env:COGNODB_PASSWORD="your-password"
```

**Linux/Mac:**
```bash
export COGNODB_URI="bolt+s://your-instance.databases.cognodb.cloud"
export COGNODB_USERNAME="cognodb"
export COGNODB_PASSWORD="your-password"
```

### 4. Run the application

```bash
./mvnw spring-boot:run
```

Or on Windows:
```powershell
.\mvnw.cmd spring-boot:run
```

### 5. Open in browser

```
http://localhost:8080
```

### 6. Load seed data

Click **"🌱 Seed Data"** in the top navigation bar, or run:

```bash
curl -X POST http://localhost:8080/api/admin/seed
```

---

## Environment Variables

| Variable | Required | Description |
|---|---|---|
| `COGNODB_URI` | ✅ | Bolt connection URI (`bolt+s://...`) |
| `COGNODB_USERNAME` | ✅ | Database username (default: `cognodb`) |
| `COGNODB_PASSWORD` | ✅ | Database password |
| `PORT` | ❌ | Server port (default: `8080`) |

---

## REST API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/students` | All students (optional `?search=name`) |
| GET | `/api/students/{id}` | Student by ID |
| GET | `/api/students/{id}/skills` | Student's skills |
| GET | `/api/students/{id}/courses` | Enrolled courses |
| GET | `/api/students/{id}/mentors` | Student's mentors |
| GET | `/api/students/{id}/jobs` | Job recommendations (multi-hop) |
| GET | `/api/students/{id}/skill-gap/{jobId}` | Skill gap analysis |
| GET | `/api/students/{id}/network-jobs` | Peer network job discovery |
| GET | `/api/jobs` | All jobs with companies |
| GET | `/api/jobs/{id}` | Job by ID |
| GET | `/api/graph/students/{id}` | Graph data for explorer |
| POST | `/api/admin/seed` | Load seed data |
| GET | `/api/health` | Application health |

---

## Graph Database Justification

CognoDB (openCypher graph database) is the right choice for this application because:

1. **Native relationship traversal** — Graph databases are optimized for following edges between nodes. Career recommendations require exactly this.

2. **Readable queries** — `(Student)-[:HAS_SKILL]->(Skill)<-[:REQUIRES_SKILL]-(Job)` is immediately understandable and maps directly to the business concept.

3. **No JOIN explosion** — Adding new relationship types (e.g., `SIMILAR_TO`, `RECOMMENDED_BY`) requires no schema migration — just new edge types.

4. **Variable-depth traversal** — Finding connections at 2, 3, or N hops is natural in Cypher but requires recursive CTEs or application-level loops in SQL.

5. **Connected data at scale** — As the student network grows, graph indexes (on nodes/edges) maintain consistent performance regardless of total data size.

---

## Screenshots

*(Add screenshots after running the application)*

| Page | Screenshot |
|---|---|
| Dashboard | `screenshots/dashboard.png` |
| Student Profile | `screenshots/student-profile.png` |
| Skill Gap Analysis | `screenshots/skill-gap.png` |
| Graph Explorer | `screenshots/graph-explorer.png` |

---

## Live Demo

🌐 **[https://student-career-network.onrender.com](https://student-career-network.onrender.com)**

*(Add the actual URL after deployment)*

---

## Demo Video

📹 **[View Demo Recording](https://your-recording-url.com)**

*(Add the actual recording URL or see RECORDING_CHECKLIST.md)*

---

## Running Tests

```bash
./mvnw test
```

Tests use Mockito mocks — no real database required.

---

## Author

**Deepika Botla**

Assignment submitted to: [hr@wexa.ai](mailto:hr@wexa.ai)
Subject: CognoDB Assignment 2 – Deepika Botla
