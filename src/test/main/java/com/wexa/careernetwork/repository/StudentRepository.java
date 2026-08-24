package com.wexa.careernetwork.repository;

import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.model.Student;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;import org.neo4j.driver.exceptions.Neo4jException;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Student graph operations.
 * Uses the official Neo4j Java Driver directly with parameterized Cypher queries.
 * Never concatenates user input into query strings.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class StudentRepository {

    private final Driver driver;

    /**
     * Returns all students ordered by graduation year descending.
     */
    public List<Student> findAll() {
        String cypher = """
                MATCH (s:Student)
                RETURN s
                ORDER BY s.graduationYear DESC
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher);
                List<Student> students = new ArrayList<>();
                while (result.hasNext()) {
                    students.add(mapStudent(result.next().get("s").asNode()));
                }
                return students;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch all students: {}", e.getMessage());
            throw new DatabaseException("Failed to retrieve students from the graph database.", e);
        }
    }

    /**
     * Finds a student by their unique ID using a parameterized query.
     */
    public Optional<Student> findById(String studentId) {
        String cypher = """
                MATCH (s:Student {id: $studentId})
                RETURN s
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("studentId", studentId));
                if (result.hasNext()) {
                    return Optional.of(mapStudent(result.next().get("s").asNode()));
                }
                return Optional.empty();
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch student {}: {}", studentId, e.getMessage());
            throw new DatabaseException("Failed to retrieve student from the graph database.", e);
        }
    }

    /**
     * Searches students by name (case-insensitive partial match).
     */
    public List<Student> searchByName(String nameQuery) {
        String cypher = """
                MATCH (s:Student)
                WHERE toLower(s.name) CONTAINS toLower($nameQuery)
                RETURN s
                ORDER BY s.name
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("nameQuery", nameQuery));
                List<Student> students = new ArrayList<>();
                while (result.hasNext()) {
                    students.add(mapStudent(result.next().get("s").asNode()));
                }
                return students;
            });
        } catch (Neo4jException e) {
            log.error("Failed to search students by name: {}", e.getMessage());
            throw new DatabaseException("Failed to search students.", e);
        }
    }

    /**
     * Returns total student count.
     */
    public long count() {
        String cypher = "MATCH (s:Student) RETURN count(s) AS total";
        try (Session session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run(cypher).single().get("total").asLong()
            );
        } catch (Neo4jException e) {
            log.error("Failed to count students: {}", e.getMessage());
            throw new DatabaseException("Failed to count students.", e);
        }
    }

    /**
     * Returns students that follow a given student (their followers).
     */
    public List<Student> findFollowers(String studentId) {
        String cypher = """
                MATCH (follower:Student)-[:FOLLOWS]->(s:Student {id: $studentId})
                RETURN follower
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("studentId", studentId));
                List<Student> students = new ArrayList<>();
                while (result.hasNext()) {
                    students.add(mapStudent(result.next().get("follower").asNode()));
                }
                return students;
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch followers: {}", e.getMessage());
            throw new DatabaseException("Failed to retrieve followers.", e);
        }
    }

    /**
     * Creates a new Student node and connects HAS_SKILL relationships to selected Skill nodes.
     */
    public Student save(Student student, List<String> skillIds) {
        String studentId = student.getId();
        if (studentId == null || studentId.isBlank()) {
            studentId = "s_" + UUID.randomUUID().toString().substring(0, 8);
            student.setId(studentId);
        }

        String cypher = """
                CREATE (s:Student {
                    id: $id,
                    name: $name,
                    email: $email,
                    college: $college,
                    branch: $branch,
                    graduationYear: $graduationYear,
                    location: $location
                })
                WITH s
                UNWIND $skillIds AS skillId
                MATCH (k:Skill) WHERE toLower(k.id) = toLower(skillId) OR toLower(k.name) = toLower(skillId)
                MERGE (s)-[:HAS_SKILL]->(k)
                RETURN s
                """;

        Map<String, Object> params = Map.of(
                "id", student.getId(),
                "name", student.getName(),
                "email", student.getEmail(),
                "college", student.getCollege(),
                "branch", student.getBranch(),
                "graduationYear", student.getGraduationYear() != null ? student.getGraduationYear() : 2026,
                "location", student.getLocation() != null ? student.getLocation() : "Remote",
                "skillIds", skillIds != null ? skillIds : List.of()
        );

        try (Session session = driver.session()) {
            return session.executeWrite(tx -> {
                Result result = tx.run(cypher, params);
                if (result.hasNext()) {
                    return mapStudent(result.next().get("s").asNode());
                }
                return student;
            });
        } catch (Neo4jException e) {
            log.error("Failed to save student {}: {}", student.getName(), e.getMessage());
            throw new DatabaseException("Failed to save student to database.", e);
        }
    }

    /**
     * Maps a Neo4j Node to a Student domain object.
     */
    private Student mapStudent(org.neo4j.driver.types.Node node) {
        return Student.builder()
                .id(node.get("id").asString(""))
                .name(node.get("name").asString(""))
                .email(node.get("email").asString(""))
                .college(node.get("college").asString(""))
                .branch(node.get("branch").asString(""))
                .graduationYear(node.get("graduationYear").asInt(0))
                .location(node.get("location").asString(""))
                .build();
    }
}
