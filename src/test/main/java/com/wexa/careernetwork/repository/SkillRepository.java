package com.wexa.careernetwork.repository;

import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.model.Course;
import com.wexa.careernetwork.model.Mentor;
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
 * Repository for Skill, Course, and Mentor graph operations.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class SkillRepository {

    private final Driver driver;

    /**
     * Returns all skills ordered by category then name.
     */
    public List<Skill> findAll() {
        String cypher = """
                MATCH (skill:Skill)
                RETURN skill
                ORDER BY skill.category, skill.name
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher);
                List<Skill> skills = new ArrayList<>();
                while (result.hasNext()) {
                    skills.add(mapSkill(result.next().get("skill").asNode()));
                }
                return skills;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch all skills: {}", e.getMessage());
            throw new DatabaseException("Failed to retrieve skills.", e);
        }
    }

    /**
     * Returns skills possessed by a student.
     */
    public List<Skill> findSkillsByStudent(String studentId) {
        String cypher = """
                MATCH (s:Student {id: $studentId})-[:HAS_SKILL]->(skill:Skill)
                RETURN skill
                ORDER BY skill.category, skill.name
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("studentId", studentId));
                List<Skill> skills = new ArrayList<>();
                while (result.hasNext()) {
                    skills.add(mapSkill(result.next().get("skill").asNode()));
                }
                return skills;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch skills for student {}: {}", studentId, e.getMessage());
            throw new DatabaseException("Failed to retrieve student skills.", e);
        }
    }

    /**
     * Returns top N most common skills across all students with their count.
     */
    public List<Map<String, Object>> findTopSkills(int limit) {
        String cypher = """
                MATCH (s:Student)-[:HAS_SKILL]->(skill:Skill)
                RETURN skill.name AS name, skill.category AS category, count(s) AS studentCount
                ORDER BY studentCount DESC
                LIMIT $limit
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("limit", limit));
                List<Map<String, Object>> topSkills = new ArrayList<>();
                while (result.hasNext()) {
                    Record r = result.next();
                    topSkills.add(Map.of(
                            "name", r.get("name").asString(),
                            "category", r.get("category").asString(),
                            "studentCount", r.get("studentCount").asLong()
                    ));
                }
                return topSkills;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch top skills: {}", e.getMessage());
            throw new DatabaseException("Failed to retrieve top skills.", e);
        }
    }

    /**
     * Returns skill statistics (student count, job count, course count).
     */
    public List<Map<String, Object>> findSkillStats() {
        String cypher = """
                MATCH (skill:Skill)
                OPTIONAL MATCH (s:Student)-[:HAS_SKILL]->(skill)
                OPTIONAL MATCH (j:Job)-[:REQUIRES_SKILL]->(skill)
                OPTIONAL MATCH (c:Course)-[:TEACHES]->(skill)
                RETURN skill.id AS id, skill.name AS name, skill.category AS category,
                       count(DISTINCT s) AS studentCount,
                       count(DISTINCT j) AS jobCount,
                       count(DISTINCT c) AS courseCount
                ORDER BY skill.category, skill.name
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher);
                List<Map<String, Object>> stats = new ArrayList<>();
                while (result.hasNext()) {
                    Record r = result.next();
                    stats.add(Map.of(
                            "id", r.get("id").asString(""),
                            "name", r.get("name").asString(""),
                            "category", r.get("category").asString("General"),
                            "studentCount", r.get("studentCount").asLong(0),
                            "jobCount", r.get("jobCount").asLong(0),
                            "courseCount", r.get("courseCount").asLong(0)
                    ));
                }
                return stats;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch skill stats: {}", e.getMessage());
            throw new DatabaseException("Failed to retrieve skill statistics.", e);
        }
    }

    /**
     * Returns total skill count.
     */
    public long count() {
        String cypher = "MATCH (skill:Skill) RETURN count(skill) AS total";
        try (Session session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run(cypher).single().get("total").asLong()
            );
        } catch (Neo4jException e) {
            throw new DatabaseException("Failed to count skills.", e);
        }
    }

    private Skill mapSkill(org.neo4j.driver.types.Node node) {
        return Skill.builder()
                .id(node.get("id").asString(""))
                .name(node.get("name").asString(""))
                .category(node.get("category").asString(""))
                .build();
    }
}
