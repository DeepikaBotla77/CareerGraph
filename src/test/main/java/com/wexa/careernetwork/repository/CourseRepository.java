package com.wexa.careernetwork.repository;

import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.model.Course;
import com.wexa.careernetwork.model.Mentor;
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
 * Repository for Course and Mentor graph operations.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class CourseRepository {

    private final Driver driver;

    /**
     * Returns all courses along with list of skills taught.
     */
    public List<Map<String, Object>> findAllWithSkills() {
        String cypher = """
                MATCH (c:Course)
                OPTIONAL MATCH (c)-[:TEACHES]->(s:Skill)
                RETURN c, collect(s.name) AS skillsTaught
                ORDER BY c.level, c.name
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher);
                List<Map<String, Object>> courses = new ArrayList<>();
                while (result.hasNext()) {
                    Record r = result.next();
                    courses.add(Map.of(
                            "course", mapCourse(r.get("c").asNode()),
                            "skillsTaught", r.get("skillsTaught").asList(Value::asString)
                    ));
                }
                return courses;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch courses with skills: {}", e.getMessage());
            throw new DatabaseException("Failed to retrieve courses.", e);
        }
    }

    /**
     * Returns all mentors with student count.
     */
    public List<Map<String, Object>> findAllMentorsWithStudentCount() {
        String cypher = """
                MATCH (m:Mentor)
                OPTIONAL MATCH (s:Student)-[:MENTORED_BY]->(m)
                RETURN m, count(s) AS studentCount
                ORDER BY m.name
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher);
                List<Map<String, Object>> mentors = new ArrayList<>();
                while (result.hasNext()) {
                    Record r = result.next();
                    mentors.add(Map.of(
                            "mentor", mapMentor(r.get("m").asNode()),
                            "studentCount", r.get("studentCount").asLong(0)
                    ));
                }
                return mentors;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch mentors with student count: {}", e.getMessage());
            throw new DatabaseException("Failed to retrieve mentors.", e);
        }
    }

    /**
     * Returns courses a student is enrolled in.
     */
    public List<Course> findCoursesByStudent(String studentId) {
        String cypher = """
                MATCH (s:Student {id: $studentId})-[:ENROLLED_IN]->(c:Course)
                RETURN c
                ORDER BY c.name
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("studentId", studentId));
                List<Course> courses = new ArrayList<>();
                while (result.hasNext()) {
                    courses.add(mapCourse(result.next().get("c").asNode()));
                }
                return courses;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch courses for student {}: {}", studentId, e.getMessage());
            throw new DatabaseException("Failed to retrieve student courses.", e);
        }
    }

    /**
     * SKILL GAP ANALYSIS QUERY — Returns:
     * - Matching skills the student already has for the target job
     * - Missing skills the student needs for the target job
     * - Courses that teach those missing skills
     *
     * This is the central feature demonstrating graph power.
     */
    public Map<String, Object> findSkillGap(String studentId, String jobId) {
        String cypher = """
                MATCH (s:Student {id: $studentId}), (j:Job {id: $jobId})
                OPTIONAL MATCH (j)-[:REQUIRES_SKILL]->(requiredSkill:Skill)
                OPTIONAL MATCH (s)-[:HAS_SKILL]->(requiredSkill)
                WITH s, j,
                     collect(DISTINCT CASE WHEN (s)-[:HAS_SKILL]->(requiredSkill) THEN requiredSkill.name END) AS matched,
                     collect(DISTINCT CASE WHEN NOT (s)-[:HAS_SKILL]->(requiredSkill) THEN requiredSkill.name END) AS missing,
                     count(requiredSkill) AS totalRequired
                RETURN matched, missing, totalRequired
                """;

        String missingCourseCypher = """
                MATCH (s:Student {id: $studentId}), (j:Job {id: $jobId})
                MATCH (j)-[:REQUIRES_SKILL]->(missingSkill:Skill)
                WHERE NOT (s)-[:HAS_SKILL]->(missingSkill)
                MATCH (course:Course)-[:TEACHES]->(missingSkill)
                RETURN DISTINCT course, missingSkill.name AS skillName
                ORDER BY course.level, course.name
                """;

        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                // Get matching and missing skills
                Result gapResult = tx.run(cypher, Map.of("studentId", studentId, "jobId", jobId));
                List<String> matched = new ArrayList<>();
                List<String> missing = new ArrayList<>();
                long totalRequired = 0;

                if (gapResult.hasNext()) {
                    Record r = gapResult.next();
                    matched = r.get("matched").asList(Value::asString)
                            .stream().filter(s -> s != null && !s.isEmpty()).toList();
                    missing = r.get("missing").asList(Value::asString)
                            .stream().filter(s -> s != null && !s.isEmpty()).toList();
                    totalRequired = r.get("totalRequired").asLong();
                }

                // Get course recommendations for missing skills
                Result courseResult = tx.run(missingCourseCypher, Map.of("studentId", studentId, "jobId", jobId));
                List<Map<String, Object>> recommendedCourses = new ArrayList<>();
                while (courseResult.hasNext()) {
                    Record cr = courseResult.next();
                    recommendedCourses.add(Map.of(
                            "course", mapCourse(cr.get("course").asNode()),
                            "skillName", cr.get("skillName").asString()
                    ));
                }

                return Map.of(
                        "matchingSkills", matched,
                        "missingSkills", missing,
                        "recommendedCourses", recommendedCourses,
                        "totalRequired", totalRequired
                );
            });
        } catch (Neo4jException e) {
            log.error("Failed to compute skill gap for student {} / job {}: {}", studentId, jobId, e.getMessage());
            throw new DatabaseException("Failed to compute skill gap analysis.", e);
        }
    }

    /**
     * Returns mentors of a student.
     */
    public List<Mentor> findMentorsByStudent(String studentId) {
        String cypher = """
                MATCH (s:Student {id: $studentId})-[:MENTORED_BY]->(m:Mentor)
                RETURN m
                ORDER BY m.name
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("studentId", studentId));
                List<Mentor> mentors = new ArrayList<>();
                while (result.hasNext()) {
                    mentors.add(mapMentor(result.next().get("m").asNode()));
                }
                return mentors;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch mentors for student {}: {}", studentId, e.getMessage());
            throw new DatabaseException("Failed to retrieve student mentors.", e);
        }
    }

    /**
     * Returns total course count.
     */
    public long count() {
        String cypher = "MATCH (c:Course) RETURN count(c) AS total";
        try (Session session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run(cypher).single().get("total").asLong()
            );
        } catch (Neo4jException e) {
            throw new DatabaseException("Failed to count courses.", e);
        }
    }

    /**
     * Returns total mentor count.
     */
    public long countMentors() {
        String cypher = "MATCH (m:Mentor) RETURN count(m) AS total";
        try (Session session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run(cypher).single().get("total").asLong()
            );
        } catch (Neo4jException e) {
            throw new DatabaseException("Failed to count mentors.", e);
        }
    }

    private Course mapCourse(org.neo4j.driver.types.Node node) {
        return Course.builder()
                .id(node.get("id").asString(""))
                .name(node.get("name").asString(""))
                .provider(node.get("provider").asString(""))
                .level(node.get("level").asString(""))
                .duration(node.get("duration").asString(""))
                .build();
    }

    private Mentor mapMentor(org.neo4j.driver.types.Node node) {
        return Mentor.builder()
                .id(node.get("id").asString(""))
                .name(node.get("name").asString(""))
                .designation(node.get("designation").asString(""))
                .company(node.get("company").asString(""))
                .build();
    }
}
