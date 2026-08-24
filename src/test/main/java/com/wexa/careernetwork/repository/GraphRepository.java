package com.wexa.careernetwork.repository;

import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.dto.GraphEdgeDto;
import com.wexa.careernetwork.dto.GraphNodeDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;
import org.neo4j.driver.exceptions.Neo4jException;
import org.neo4j.driver.types.Node;
import org.neo4j.driver.types.Relationship;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * Repository for Graph Explorer operations.
 * Fetches nodes and relationships for a given student's neighborhood
 * to render in Cytoscape.js.
 *
 * FIX: Node IDs use type_customId format. We now maintain a map from
 * Neo4j elementId -> graphId so that edges can correctly reference node IDs.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class GraphRepository {

    private final Driver driver;

    /**
     * Returns the subgraph centered on a student, including all connected
     * nodes and relationships up to 2 hops.
     * Used by the Graph Explorer feature.
     */
    public Map<String, Object> getStudentSubgraph(String studentId) {
        String cypher = """
                MATCH (s:Student {id: $studentId})
                OPTIONAL MATCH (s)-[r1:HAS_SKILL]->(skill:Skill)
                OPTIONAL MATCH (s)-[r2:ENROLLED_IN]->(course:Course)
                OPTIONAL MATCH (s)-[r3:MENTORED_BY]->(mentor:Mentor)
                OPTIONAL MATCH (s)-[r4:FOLLOWS]->(peer:Student)
                OPTIONAL MATCH (skill)<-[r5:REQUIRES_SKILL]-(job:Job)<-[r6:OFFERS]-(company:Company)
                OPTIONAL MATCH (mentor)-[r7:WORKS_AT]->(mentorCompany:Company)
                RETURN s, skill, course, mentor, peer, job, company, mentorCompany,
                       r1, r2, r3, r4, r5, r6, r7
                """;
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher, Map.of("studentId", studentId));
                Set<String> nodeIds = new HashSet<>();
                Set<String> edgeIds = new HashSet<>();
                List<GraphNodeDto> nodes = new ArrayList<>();
                List<GraphEdgeDto> edges = new ArrayList<>();
                // KEY FIX: Map from Neo4j elementId -> our graphId (e.g. "student_s03")
                Map<String, String> elementIdToGraphId = new HashMap<>();

                while (result.hasNext()) {
                    org.neo4j.driver.Record r = result.next();

                    // Collect nodes — also registers elementId -> graphId mapping
                    addNodeIfPresent(r, "s",            "Student", nodes, nodeIds, elementIdToGraphId);
                    addNodeIfPresent(r, "skill",        "Skill",   nodes, nodeIds, elementIdToGraphId);
                    addNodeIfPresent(r, "course",       "Course",  nodes, nodeIds, elementIdToGraphId);
                    addNodeIfPresent(r, "mentor",       "Mentor",  nodes, nodeIds, elementIdToGraphId);
                    addNodeIfPresent(r, "peer",         "Student", nodes, nodeIds, elementIdToGraphId);
                    addNodeIfPresent(r, "job",          "Job",     nodes, nodeIds, elementIdToGraphId);
                    addNodeIfPresent(r, "company",      "Company", nodes, nodeIds, elementIdToGraphId);
                    addNodeIfPresent(r, "mentorCompany","Company", nodes, nodeIds, elementIdToGraphId);

                    // Collect relationships — uses elementId map to look up correct source/target
                    addEdgeIfPresent(r, "r1", edges, edgeIds, elementIdToGraphId);
                    addEdgeIfPresent(r, "r2", edges, edgeIds, elementIdToGraphId);
                    addEdgeIfPresent(r, "r3", edges, edgeIds, elementIdToGraphId);
                    addEdgeIfPresent(r, "r4", edges, edgeIds, elementIdToGraphId);
                    addEdgeIfPresent(r, "r5", edges, edgeIds, elementIdToGraphId);
                    addEdgeIfPresent(r, "r6", edges, edgeIds, elementIdToGraphId);
                    addEdgeIfPresent(r, "r7", edges, edgeIds, elementIdToGraphId);
                }

                return Map.of("nodes", nodes, "edges", edges);
            });
        } catch (Neo4jException e) {
            log.error("Failed to fetch subgraph for student {}: {}", studentId, e.getMessage());
            throw new DatabaseException("Failed to load graph explorer data.", e);
        }
    }

    /**
     * Returns all students as a list for the graph explorer selector.
     */
    public List<Map<String, String>> findAllStudentNamesAndIds() {
        String cypher = "MATCH (s:Student) RETURN s.id AS id, s.name AS name ORDER BY s.name";
        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher);
                List<Map<String, String>> list = new ArrayList<>();
                while (result.hasNext()) {
                    org.neo4j.driver.Record r = result.next();
                    list.add(Map.of("id", r.get("id").asString(), "name", r.get("name").asString()));
                }
                return list;
            });
        } catch (Neo4jException e) {
            throw new DatabaseException("Failed to load student list.", e);
        }
    }

    /**
     * Returns total company count.
     */
    public long countCompanies() {
        String cypher = "MATCH (c:Company) RETURN count(c) AS total";
        try (Session session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run(cypher).single().get("total").asLong()
            );
        } catch (Neo4jException e) {
            throw new DatabaseException("Failed to count companies.", e);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void addNodeIfPresent(org.neo4j.driver.Record r, String key, String type,
                                   List<GraphNodeDto> nodes, Set<String> seen,
                                   Map<String, String> elementIdToGraphId) {
        try {
            var value = r.get(key);
            if (value == null || value.isNull()) return;
            Node node = value.asNode();
            String graphId = type.toLowerCase() + "_" + extractId(node);
            // Always register the mapping even if node already added (needed for edge lookup)
            elementIdToGraphId.put(node.elementId(), graphId);
            if (seen.add(graphId)) {
                Map<String, Object> props = new HashMap<>(node.asMap());
                String label = getLabel(node, type);
                nodes.add(GraphNodeDto.builder()
                        .id(graphId)
                        .label(label)
                        .type(type)
                        .properties(props)
                        .build());
            }
        } catch (Exception ignored) {
            // Node may be null for optional matches — safe to skip
        }
    }

    private void addEdgeIfPresent(org.neo4j.driver.Record r, String key,
                                   List<GraphEdgeDto> edges, Set<String> seen,
                                   Map<String, String> elementIdToGraphId) {
        try {
            var value = r.get(key);
            if (value == null || value.isNull()) return;
            Relationship rel = value.asRelationship();
            String edgeId = "e_" + rel.id();
            if (seen.add(edgeId)) {
                // Look up our assigned graphIds via Neo4j elementId
                String srcId = elementIdToGraphId.get(rel.startNodeElementId());
                String tgtId = elementIdToGraphId.get(rel.endNodeElementId());
                if (srcId == null || tgtId == null) return; // nodes not in our result set
                edges.add(GraphEdgeDto.builder()
                        .id(edgeId)
                        .source(srcId)
                        .target(tgtId)
                        .label(rel.type())
                        .build());
            }
        } catch (Exception ignored) {
            // Relationship may be null for optional matches — safe to skip
        }
    }

    private String extractId(Node node) {
        Value idVal = node.get("id");
        if (!idVal.isNull()) return idVal.asString();
        return node.elementId().replaceAll("[^a-zA-Z0-9]", "");
    }

    private String getLabel(Node node, String type) {
        return switch (type) {
            case "Student" -> node.get("name").asString("Student");
            case "Skill"   -> node.get("name").asString("Skill");
            case "Course"  -> node.get("name").asString("Course");
            case "Job"     -> node.get("title").asString("Job");
            case "Company" -> node.get("name").asString("Company");
            case "Mentor"  -> node.get("name").asString("Mentor");
            default        -> type;
        };
    }
}
