package com.wexa.careernetwork.repository;

import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.model.Company;
import com.wexa.careernetwork.model.Job;
import com.wexa.careernetwork.model.Skill;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;import org.neo4j.driver.exceptions.Neo4jException;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * Repository for Job graph operations.
 * Uses the official Neo4j Java Driver with parameterized Cypher queries.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class JobRepository {

    private final Driver driver;

    /**
     * Returns all jobs with their companies.
     */
    public List<Map<String, Object>> findAllWithCompany() {
        String cypher = """
                MATCH (c:Company)-[:OFFERS]->(j:Job)
                RETURN j, c
                ORDER BY j.title
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher);
                List<Map<String, Object>> jobs = new ArrayList<>();
                while (result.hasNext()) {
                    Record r = result.next();
                    jobs.add(Map.of(
                            "job", mapJob(r.get("j").asNode()),
                            "company", mapCompany(r.get("c").asNode())
                    ));
                }
                return jobs;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch all jobs: {}", e.getMessage());
            throw new DatabaseException("Failed to retrieve jobs from the graph database.", e);
        }
    }

    /**
     * Returns all companies with their offered job count and job titles.
     */
    public List<Map<String, Object>> findAllCompaniesWithJobCount() {
        String cypher = """
                MATCH (c:Company)
                OPTIONAL MATCH (c)-[:OFFERS]->(j:Job)
                RETURN c, count(j) AS jobCount, collect(j.title) AS availableJobs
                ORDER BY c.name
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher);
                List<Map<String, Object>> companies = new ArrayList<>();
                while (result.hasNext()) {
                    Record r = result.next();
                    companies.add(Map.of(
                            "company", mapCompany(r.get("c").asNode()),
                            "jobCount", r.get("jobCount").asLong(0),
                            "availableJobs", r.get("availableJobs").asList(Value::asString)
                    ));
                }
                return companies;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch companies with job count: {}", e.getMessage());
            throw new DatabaseException("Failed to retrieve companies.", e);
        }
    }

    /**
     * Finds a job by its unique ID with its company.
     */
    public Optional<Map<String, Object>> findByIdWithCompany(String jobId) {
        String cypher = """
                MATCH (c:Company)-[:OFFERS]->(j:Job {id: $jobId})
                RETURN j, c
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("jobId", jobId));
                if (result.hasNext()) {
                    Record r = result.next();
                    return Optional.of(Map.of(
                            "job", mapJob(r.get("j").asNode()),
                            "company", mapCompany(r.get("c").asNode())
                    ));
                }
                return Optional.empty();
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch job {}: {}", jobId, e.getMessage());
            throw new DatabaseException("Failed to retrieve job.", e);
        }
    }

    /**
     * Returns the required skills for a job.
     */
    public List<Skill> findRequiredSkills(String jobId) {
        String cypher = """
                MATCH (j:Job {id: $jobId})-[:REQUIRES_SKILL]->(skill:Skill)
                RETURN skill
                ORDER BY skill.name
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("jobId", jobId));
                List<Skill> skills = new ArrayList<>();
                while (result.hasNext()) {
                    skills.add(mapSkill(result.next().get("skill").asNode()));
                }
                return skills;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch required skills for job {}: {}", jobId, e.getMessage());
            throw new DatabaseException("Failed to retrieve required skills.", e);
        }
    }

    /**
     * MULTI-HOP QUERY (3 hops): Student → HAS_SKILL → Skill ← REQUIRES_SKILL ← Job ← OFFERS ← Company
     *
     * Returns job recommendations for a student based on matching skills,
     * including the company offering the job and count of matching skills.
     * This is the core graph traversal that demonstrates why a graph DB is powerful.
     */
    public List<Map<String, Object>> findJobRecommendationsForStudent(String studentId) {
        String cypher = """
                MATCH (s:Student {id: $studentId})-[:HAS_SKILL]->(skill:Skill)<-[:REQUIRES_SKILL]-(j:Job)<-[:OFFERS]-(c:Company)
                WITH j, c, count(skill) AS matchingSkills, collect(skill.name) AS matchedSkillNames
                MATCH (j)-[:REQUIRES_SKILL]->(allSkill:Skill)
                WITH j, c, matchingSkills, matchedSkillNames, count(allSkill) AS totalRequired
                RETURN j, c, matchingSkills, matchedSkillNames, totalRequired
                ORDER BY matchingSkills DESC, j.title
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("studentId", studentId));
                List<Map<String, Object>> recommendations = new ArrayList<>();
                while (result.hasNext()) {
                    Record r = result.next();
                    recommendations.add(Map.of(
                            "job", mapJob(r.get("j").asNode()),
                            "company", mapCompany(r.get("c").asNode()),
                            "matchingSkills", r.get("matchingSkills").asLong(),
                            "matchedSkillNames", r.get("matchedSkillNames").asList(Value::asString),
                            "totalRequired", r.get("totalRequired").asLong()
                    ));
                }
                return recommendations;
            });
        } catch (Neo4jException e) {
            log.error("Failed to get job recommendations for student {}: {}", studentId, e.getMessage());
            throw new DatabaseException("Failed to retrieve job recommendations.", e);
        }
    }

    /**
     * NETWORK JOB DISCOVERY (3-hop, awkward in SQL):
     * Student → FOLLOWS → Peer → HAS_SKILL → Skill ← REQUIRES_SKILL ← Job
     *
     * Finds jobs relevant to skills that peers of the student have,
     * but which the student themselves does not yet have.
     * This type of relationship traversal is natural in a graph but
     * would require multiple JOINs and subqueries in a relational database.
     */
    public List<Map<String, Object>> findNetworkJobDiscovery(String studentId) {
        String cypher = """
                MATCH (s:Student {id: $studentId})-[:FOLLOWS]->(peer:Student)-[:HAS_SKILL]->(skill:Skill)<-[:REQUIRES_SKILL]-(j:Job)
                WHERE NOT (s)-[:HAS_SKILL]->(skill)
                WITH j, collect(DISTINCT peer.name) AS peers, collect(DISTINCT skill.name) AS newSkills, count(DISTINCT skill) AS relevance
                RETURN j, peers, newSkills, relevance
                ORDER BY relevance DESC
                LIMIT 10
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("studentId", studentId));
                List<Map<String, Object>> discoveries = new ArrayList<>();
                while (result.hasNext()) {
                    Record r = result.next();
                    discoveries.add(Map.of(
                            "job", mapJob(r.get("j").asNode()),
                            "peers", r.get("peers").asList(Value::asString),
                            "newSkills", r.get("newSkills").asList(Value::asString),
                            "relevance", r.get("relevance").asLong()
                    ));
                }
                return discoveries;
            });
        } catch (Neo4jException e) {
            log.error("Failed to get network job discovery for student {}: {}", studentId, e.getMessage());
            throw new DatabaseException("Failed to retrieve network job discoveries.", e);
        }
    }

    /**
     * Returns total job count.
     */
    public long count() {
        String cypher = "MATCH (j:Job) RETURN count(j) AS total";
        try (Session session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run(cypher).single().get("total").asLong()
            );
        } catch (Neo4jException e) {
            throw new DatabaseException("Failed to count jobs.", e);
        }
    }

    private Job mapJob(org.neo4j.driver.types.Node node) {
        return Job.builder()
                .id(node.get("id").asString(""))
                .title(node.get("title").asString(""))
                .level(node.get("level").asString(""))
                .location(node.get("location").asString(""))
                .salaryRange(node.get("salaryRange").asString(""))
                .build();
    }

    private Company mapCompany(org.neo4j.driver.types.Node node) {
        return Company.builder()
                .id(node.get("id").asString(""))
                .name(node.get("name").asString(""))
                .industry(node.get("industry").asString(""))
                .location(node.get("location").asString(""))
                .build();
    }

    private Skill mapSkill(org.neo4j.driver.types.Node node) {
        return Skill.builder()
                .id(node.get("id").asString(""))
                .name(node.get("name").asString(""))
                .category(node.get("category").asString(""))
                .build();
    }
}
