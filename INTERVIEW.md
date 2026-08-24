# INTERVIEW.md — Student Career Network

Interview preparation guide for the CognoDB Take-Home Assignment.

---

## Q1: Why did you choose this use case?

**Answer:** I chose the "Student Career Network" because career recommendations are fundamentally a relationship problem. Students have skills. Skills are required by jobs. Companies offer jobs. Courses teach skills. Mentors work at companies. These are all natural graph connections.

In a relational database, each of these would be a separate table, and answering "which jobs match my skills?" would require multiple JOINs. In a graph database, it's one traversal. The use case strongly justifies the graph model.

---

## Q2: Why use a graph database instead of a relational database?

**Answer:** Three reasons:

1. **Multi-hop traversal** — Career queries like "find jobs matching my skills, then find companies offering those jobs, then find mentors at those companies" are 3-hop graph traversals. In Cypher: `(Student)-[:HAS_SKILL]->(Skill)<-[:REQUIRES_SKILL]-(Job)<-[:OFFERS]-(Company)`. In SQL, that's 3+ JOINs that become harder to read as depth grows.

2. **Schema flexibility** — Adding a new relationship (like `Student-SIMILAR_TO-Student`) in a graph requires no migration. In SQL, you'd add a join table.

3. **Peer network query** — Finding jobs through a student's peer network (`Student → FOLLOWS → Peer → HAS_SKILL → Skill ← REQUIRES_SKILL ← Job`) is almost impossible to express cleanly in SQL without CTEs and multiple subqueries. In Cypher it's one pattern.

---

## Q3: What nodes does your graph have?

**Answer:** Six node types:
- **Student** — The central actor. Has skills, takes courses, has mentors, follows peers.
- **Skill** — A technical capability (Java, Python, Docker, etc.).
- **Course** — An online course that teaches one or more skills.
- **Job** — A position that requires certain skills.
- **Company** — An organization that offers jobs.
- **Mentor** — A professional who mentors students and works at a company.

---

## Q4: What relationships did you implement?

**Answer:** Nine relationship types:
- `Student -[:HAS_SKILL]→ Skill` — skill acquisition
- `Student -[:ENROLLED_IN]→ Course` — learning path
- `Student -[:INTERESTED_IN]→ Job` — job bookmarks
- `Student -[:MENTORED_BY]→ Mentor` — mentorship
- `Student -[:FOLLOWS]→ Student` — peer network
- `Course -[:TEACHES]→ Skill` — learning outcomes
- `Job -[:REQUIRES_SKILL]→ Skill` — job requirements
- `Company -[:OFFERS]→ Job` — job postings
- `Mentor -[:WORKS_AT]→ Company` — mentor employment

---

## Q5: How do job recommendations work?

**Answer:** The job recommendation query traverses 3 hops:
```
Student → HAS_SKILL → Skill ← REQUIRES_SKILL ← Job ← OFFERS ← Company
```

Cypher:
```cypher
MATCH (s:Student {id: $studentId})-[:HAS_SKILL]->(skill:Skill)
      <-[:REQUIRES_SKILL]-(job:Job)<-[:OFFERS]-(company:Company)
WITH job, company, count(skill) AS matchingSkills, collect(skill.name) AS matchedNames
MATCH (job)-[:REQUIRES_SKILL]->(allSkill:Skill)
WITH job, company, matchingSkills, matchedNames, count(allSkill) AS totalRequired
RETURN job, company, matchingSkills, totalRequired
ORDER BY matchingSkills DESC
```

I also calculate `matchPercentage = (matchingSkills / totalRequired) * 100` in the service layer and return it in the DTO.

---

## Q6: How does multi-hop traversal work?

**Answer:** A multi-hop traversal follows a chain of relationships in the graph. In my implementation, the 3-hop traversal is:

1. **Hop 1:** From Student, follow `HAS_SKILL` edges to reach Skill nodes
2. **Hop 2:** From Skill, follow `REQUIRES_SKILL` edges backwards to reach Job nodes
3. **Hop 3:** From Job, follow `OFFERS` edges backwards to reach Company nodes

At each hop, the graph engine follows only the relevant edges, making it highly efficient. The result tells us: which jobs at which companies match this student's skill set?

---

## Q7: What is the "awkward in SQL" query you implemented?

**Answer:** The peer network job discovery:

```cypher
MATCH (s:Student {id: $studentId})-[:FOLLOWS]->(peer:Student)
      -[:HAS_SKILL]->(skill:Skill)<-[:REQUIRES_SKILL]-(job:Job)
WHERE NOT (s)-[:HAS_SKILL]->(skill)
RETURN DISTINCT job.title, collect(DISTINCT peer.name) AS peers,
       collect(DISTINCT skill.name) AS newSkills
```

This finds jobs that peers of the student have skills for, but the student doesn't. In SQL you'd need:
1. A self-join on the follows table to find peers
2. A join to student_skills filtered by peer IDs
3. A join to job_skills
4. A `NOT EXISTS` subquery to exclude the student's own skills
5. Aggregations across all joins

The graph query is a natural traversal that directly models the business question.

---

## Q8: How does the Neo4j Java Driver connect to CognoDB?

**Answer:** CognoDB supports the Bolt protocol (v5.0-5.4) and is fully compatible with the official Neo4j Java Driver. The connection is:

```java
Driver driver = GraphDatabase.driver(
    uri,                              // bolt+s://instance.databases.cognodb.cloud
    AuthTokens.basic(username, password),
    Config.builder()
          .withMaxConnectionPoolSize(20)
          .withUserAgent("student-career-network/1.0.0")
          .build()
);
driver.verifyConnectivity();
```

I use `driver.session().executeRead()` for queries and `driver.session().executeWrite()` for writes. All Cypher queries use parameterized maps (`Map.of("studentId", studentId)`) — never string concatenation.

---

## Q9: How do environment variables protect credentials?

**Answer:** The application reads credentials exclusively from environment variables via Spring Boot properties:

```properties
spring.neo4j.uri=${COGNODB_URI}
spring.neo4j.authentication.username=${COGNODB_USERNAME}
spring.neo4j.authentication.password=${COGNODB_PASSWORD}
```

I never hard-code credentials. The `.env` file is in `.gitignore` so it's never committed. For deployment on Render, I set the environment variables in the Render dashboard. I also mask the URI in logs to prevent accidental credential leakage.

---

## Q10: How is the application deployed?

**Answer:** The application is deployed on Render.com using Docker:

1. A multi-stage Dockerfile builds the JAR with Maven in stage 1
2. Stage 2 uses a slim JRE Alpine image to run the JAR
3. The Docker image is built by Render from the GitHub repository
4. Environment variables (`COGNODB_URI`, `COGNODB_USERNAME`, `COGNODB_PASSWORD`) are set in the Render dashboard — not committed to Git
5. Render provides a public HTTPS URL

The free tier has cold starts (app sleeps after 15 minutes of inactivity), which is acceptable for a demo assignment.

---

## Q11: What is Skill Gap Analysis and how does it work?

**Answer:** Given a student ID and a job ID, skill gap analysis returns:

- **Matching skills** — skills the student has that the job requires
- **Missing skills** — skills the job requires that the student lacks
- **Recommended courses** — courses that teach the missing skills

It runs two Cypher queries:
1. Find required skills, classify each as matching or missing based on whether `(Student)-[:HAS_SKILL]->(Skill)` exists
2. For each missing skill, traverse `(Course)-[:TEACHES]->(MissingSkill)` to find recommendations

---

## Q12: How would you extend this application?

**Answer:**
1. **Real-time skill matching** — Allow students to update skills and instantly see updated recommendations
2. **Career path planning** — Given a target job, show the optimal learning sequence using shortest-path algorithms
3. **Alumni network** — Add a `Graduate` label and model "graduated students now working at X"
4. **Similar students** — `MATCH (s)-[:HAS_SKILL]->(skill)<-[:HAS_SKILL]-(other)` to find students with similar profiles
5. **Cypher `EXPLAIN`/`PROFILE`** — I'd use CognoDB's query profiling to optimize slow traversals for large datasets

---

## Q13: How did you ensure no Cypher injection vulnerabilities?

**Answer:** Every Cypher query uses parameterized execution. For example:

```java
String cypher = "MATCH (s:Student {id: $studentId}) RETURN s";
tx.run(cypher, Map.of("studentId", studentId));
```

The `studentId` value is passed as a parameter, never concatenated into the query string. The Neo4j driver handles escaping and type-safe transmission of parameters. I also validate all input IDs (null/blank checks) in the service layer before they reach the repository.
