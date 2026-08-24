package com.wexa.careernetwork.service;

import com.wexa.careernetwork.exception.DatabaseException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.exceptions.Neo4jException;
import org.springframework.stereotype.Service;

/**
 * Service that loads seed data into CognoDB.
 * Uses MERGE statements so it is safe to run multiple times.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SeedDataService {

    private final Driver driver;

    public void seedAll() {
        log.info("Starting CognoDB seed data loading...");
        try (Session session = driver.session()) {
            // Schema constraints
            executeConstraints(session);
            // Seed nodes and relationships
            seedCompanies(session);
            seedSkills(session);
            seedCourses(session);
            seedCourseTeachesSkill(session);
            seedJobs(session);
            seedCompanyOffersJob(session);
            seedJobRequiresSkill(session);
            seedMentors(session);
            seedMentorWorksAt(session);
            seedStudents(session);
            seedStudentHasSkill(session);
            seedStudentEnrolledIn(session);
            seedStudentMentoredBy(session);
            seedStudentFollows(session);
            seedStudentInterestedIn(session);
            log.info("✅ Seed data loaded successfully.");
        } catch (Neo4jException e) {
            log.error("❌ Seed data loading failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to load seed data: " + e.getMessage(), e);
        }
    }

    private void executeConstraints(Session session) {
        log.info("Creating constraints...");
        String[] constraints = {
            "CREATE CONSTRAINT student_id_unique IF NOT EXISTS FOR (s:Student) REQUIRE s.id IS UNIQUE",
            "CREATE CONSTRAINT skill_id_unique IF NOT EXISTS FOR (sk:Skill) REQUIRE sk.id IS UNIQUE",
            "CREATE CONSTRAINT course_id_unique IF NOT EXISTS FOR (c:Course) REQUIRE c.id IS UNIQUE",
            "CREATE CONSTRAINT job_id_unique IF NOT EXISTS FOR (j:Job) REQUIRE j.id IS UNIQUE",
            "CREATE CONSTRAINT company_id_unique IF NOT EXISTS FOR (co:Company) REQUIRE co.id IS UNIQUE",
            "CREATE CONSTRAINT mentor_id_unique IF NOT EXISTS FOR (m:Mentor) REQUIRE m.id IS UNIQUE"
        };
        for (String c : constraints) {
            try {
                session.executeWriteWithoutResult(tx -> tx.run(c));
            } catch (Exception e) {
                log.warn("Constraint already exists or not supported, skipping: {}", e.getMessage());
            }
        }
    }

    private void seedCompanies(Session session) {
        log.info("Seeding companies...");
        String[] companies = {
            "MERGE (co:Company {id: 'company-01'}) SET co.name = 'Infosys Technologies', co.industry = 'IT Services', co.location = 'Bengaluru, India'",
            "MERGE (co:Company {id: 'company-02'}) SET co.name = 'Flipkart', co.industry = 'E-Commerce', co.location = 'Bengaluru, India'",
            "MERGE (co:Company {id: 'company-03'}) SET co.name = 'Zerodha', co.industry = 'FinTech', co.location = 'Bengaluru, India'",
            "MERGE (co:Company {id: 'company-04'}) SET co.name = 'Swiggy', co.industry = 'Food Tech', co.location = 'Bengaluru, India'",
            "MERGE (co:Company {id: 'company-05'}) SET co.name = 'BYJUS', co.industry = 'EdTech', co.location = 'Bengaluru, India'",
            "MERGE (co:Company {id: 'company-06'}) SET co.name = 'Amazon Web Services', co.industry = 'Cloud Computing', co.location = 'Hyderabad, India'",
            "MERGE (co:Company {id: 'company-07'}) SET co.name = 'Freshworks', co.industry = 'SaaS', co.location = 'Chennai, India'"
        };
        for (String q : companies) session.executeWriteWithoutResult(tx -> tx.run(q));
    }

    private void seedSkills(Session session) {
        log.info("Seeding skills...");
        String[] skills = {
            "MERGE (sk:Skill {id: 'skill-01'}) SET sk.name = 'Java', sk.category = 'Backend'",
            "MERGE (sk:Skill {id: 'skill-02'}) SET sk.name = 'Spring Boot', sk.category = 'Backend'",
            "MERGE (sk:Skill {id: 'skill-03'}) SET sk.name = 'SQL', sk.category = 'Database'",
            "MERGE (sk:Skill {id: 'skill-04'}) SET sk.name = 'React', sk.category = 'Frontend'",
            "MERGE (sk:Skill {id: 'skill-05'}) SET sk.name = 'JavaScript', sk.category = 'Frontend'",
            "MERGE (sk:Skill {id: 'skill-06'}) SET sk.name = 'Python', sk.category = 'Backend'",
            "MERGE (sk:Skill {id: 'skill-07'}) SET sk.name = 'Docker', sk.category = 'DevOps'",
            "MERGE (sk:Skill {id: 'skill-08'}) SET sk.name = 'Git', sk.category = 'DevOps'",
            "MERGE (sk:Skill {id: 'skill-09'}) SET sk.name = 'AWS', sk.category = 'Cloud'",
            "MERGE (sk:Skill {id: 'skill-10'}) SET sk.name = 'Node.js', sk.category = 'Backend'",
            "MERGE (sk:Skill {id: 'skill-11'}) SET sk.name = 'Machine Learning', sk.category = 'Data Science'",
            "MERGE (sk:Skill {id: 'skill-12'}) SET sk.name = 'Apache Kafka', sk.category = 'Backend'",
            "MERGE (sk:Skill {id: 'skill-13'}) SET sk.name = 'Kubernetes', sk.category = 'DevOps'",
            "MERGE (sk:Skill {id: 'skill-14'}) SET sk.name = 'MongoDB', sk.category = 'Database'",
            "MERGE (sk:Skill {id: 'skill-15'}) SET sk.name = 'TypeScript', sk.category = 'Frontend'",
            "MERGE (sk:Skill {id: 'skill-16'}) SET sk.name = 'GraphQL', sk.category = 'Backend'",
            "MERGE (sk:Skill {id: 'skill-17'}) SET sk.name = 'Redis', sk.category = 'Database'",
            "MERGE (sk:Skill {id: 'skill-18'}) SET sk.name = 'Pandas', sk.category = 'Data Science'"
        };
        for (String q : skills) session.executeWriteWithoutResult(tx -> tx.run(q));
    }

    private void seedCourses(Session session) {
        log.info("Seeding courses...");
        String[] courses = {
            "MERGE (c:Course {id: 'course-01'}) SET c.name = 'Spring Boot Masterclass', c.provider = 'Udemy', c.level = 'Intermediate', c.duration = '20 hours'",
            "MERGE (c:Course {id: 'course-02'}) SET c.name = 'React - The Complete Guide', c.provider = 'Udemy', c.level = 'Beginner', c.duration = '48 hours'",
            "MERGE (c:Course {id: 'course-03'}) SET c.name = 'AWS Solutions Architect', c.provider = 'Coursera', c.level = 'Advanced', c.duration = '12 weeks'",
            "MERGE (c:Course {id: 'course-04'}) SET c.name = 'Docker and Kubernetes Bootcamp', c.provider = 'Udemy', c.level = 'Intermediate', c.duration = '22 hours'",
            "MERGE (c:Course {id: 'course-05'}) SET c.name = 'Machine Learning Specialization', c.provider = 'Coursera', c.level = 'Advanced', c.duration = '16 weeks'",
            "MERGE (c:Course {id: 'course-06'}) SET c.name = 'Python for Data Science', c.provider = 'edX', c.level = 'Beginner', c.duration = '10 weeks'",
            "MERGE (c:Course {id: 'course-07'}) SET c.name = 'Apache Kafka Fundamentals', c.provider = 'Pluralsight', c.level = 'Intermediate', c.duration = '8 hours'",
            "MERGE (c:Course {id: 'course-08'}) SET c.name = 'TypeScript Deep Dive', c.provider = 'Udemy', c.level = 'Intermediate', c.duration = '14 hours'",
            "MERGE (c:Course {id: 'course-09'}) SET c.name = 'Node.js - The Complete Guide', c.provider = 'Udemy', c.level = 'Beginner', c.duration = '36 hours'",
            "MERGE (c:Course {id: 'course-10'}) SET c.name = 'GraphQL with Java and Spring', c.provider = 'Pluralsight', c.level = 'Advanced', c.duration = '10 hours'"
        };
        for (String q : courses) session.executeWriteWithoutResult(tx -> tx.run(q));
    }

    private void seedCourseTeachesSkill(Session session) {
        log.info("Seeding Course TEACHES Skill...");
        String[][] pairs = {
            {"course-01","skill-02"},{"course-01","skill-01"},
            {"course-02","skill-04"},{"course-02","skill-05"},
            {"course-03","skill-09"},{"course-03","skill-13"},
            {"course-04","skill-07"},{"course-04","skill-13"},
            {"course-05","skill-11"},{"course-05","skill-06"},{"course-05","skill-18"},
            {"course-06","skill-06"},{"course-06","skill-18"},
            {"course-07","skill-12"},
            {"course-08","skill-15"},{"course-08","skill-05"},
            {"course-09","skill-10"},{"course-09","skill-05"},
            {"course-10","skill-16"},{"course-10","skill-02"}
        };
        for (String[] pair : pairs) {
            String q = "MATCH (c:Course {id: '" + pair[0] + "'}), (sk:Skill {id: '" + pair[1] + "'}) MERGE (c)-[:TEACHES]->(sk)";
            session.executeWriteWithoutResult(tx -> tx.run(q));
        }
    }

    private void seedJobs(Session session) {
        log.info("Seeding jobs...");
        String[] jobs = {
            "MERGE (j:Job {id: 'job-01'}) SET j.title = 'Java Backend Developer', j.level = 'Mid', j.location = 'Bengaluru, India', j.salaryRange = 'INR 12L - 20L'",
            "MERGE (j:Job {id: 'job-02'}) SET j.title = 'Full Stack Engineer', j.level = 'Mid', j.location = 'Bengaluru, India', j.salaryRange = 'INR 15L - 25L'",
            "MERGE (j:Job {id: 'job-03'}) SET j.title = 'Data Scientist', j.level = 'Senior', j.location = 'Hyderabad, India', j.salaryRange = 'INR 18L - 35L'",
            "MERGE (j:Job {id: 'job-04'}) SET j.title = 'Frontend React Developer', j.level = 'Junior', j.location = 'Remote', j.salaryRange = 'INR 8L - 14L'",
            "MERGE (j:Job {id: 'job-05'}) SET j.title = 'DevOps Engineer', j.level = 'Mid', j.location = 'Hyderabad, India', j.salaryRange = 'INR 14L - 22L'",
            "MERGE (j:Job {id: 'job-06'}) SET j.title = 'Cloud Solutions Architect', j.level = 'Senior', j.location = 'Bengaluru, India', j.salaryRange = 'INR 25L - 45L'",
            "MERGE (j:Job {id: 'job-07'}) SET j.title = 'Backend Node.js Developer', j.level = 'Junior', j.location = 'Chennai, India', j.salaryRange = 'INR 8L - 14L'",
            "MERGE (j:Job {id: 'job-08'}) SET j.title = 'Machine Learning Engineer', j.level = 'Senior', j.location = 'Bengaluru, India', j.salaryRange = 'INR 22L - 40L'",
            "MERGE (j:Job {id: 'job-09'}) SET j.title = 'Platform Engineering Lead', j.level = 'Senior', j.location = 'Bengaluru, India', j.salaryRange = 'INR 30L - 50L'",
            "MERGE (j:Job {id: 'job-10'}) SET j.title = 'Junior Java Developer', j.level = 'Junior', j.location = 'Pune, India', j.salaryRange = 'INR 5L - 10L'",
            "MERGE (j:Job {id: 'job-11'}) SET j.title = 'API Developer GraphQL', j.level = 'Mid', j.location = 'Remote', j.salaryRange = 'INR 12L - 20L'",
            "MERGE (j:Job {id: 'job-12'}) SET j.title = 'SaaS Product Engineer', j.level = 'Mid', j.location = 'Chennai, India', j.salaryRange = 'INR 14L - 22L'"
        };
        for (String q : jobs) session.executeWriteWithoutResult(tx -> tx.run(q));
    }

    private void seedCompanyOffersJob(Session session) {
        log.info("Seeding Company OFFERS Job...");
        String[][] pairs = {
            {"company-01","job-01"},{"company-01","job-10"},
            {"company-02","job-02"},{"company-02","job-04"},
            {"company-03","job-11"},
            {"company-04","job-07"},{"company-04","job-05"},
            {"company-05","job-12"},
            {"company-06","job-06"},{"company-06","job-03"},{"company-06","job-08"},
            {"company-07","job-09"}
        };
        for (String[] pair : pairs) {
            String q = "MATCH (co:Company {id: '" + pair[0] + "'}), (j:Job {id: '" + pair[1] + "'}) MERGE (co)-[:OFFERS]->(j)";
            session.executeWriteWithoutResult(tx -> tx.run(q));
        }
    }

    private void seedJobRequiresSkill(Session session) {
        log.info("Seeding Job REQUIRES_SKILL...");
        String[][] pairs = {
            {"job-01","skill-01"},{"job-01","skill-02"},{"job-01","skill-03"},{"job-01","skill-08"},
            {"job-02","skill-01"},{"job-02","skill-02"},{"job-02","skill-04"},{"job-02","skill-05"},{"job-02","skill-03"},
            {"job-03","skill-06"},{"job-03","skill-11"},{"job-03","skill-18"},{"job-03","skill-03"},
            {"job-04","skill-04"},{"job-04","skill-05"},{"job-04","skill-15"},
            {"job-05","skill-07"},{"job-05","skill-13"},{"job-05","skill-08"},{"job-05","skill-09"},
            {"job-06","skill-09"},{"job-06","skill-13"},{"job-06","skill-07"},{"job-06","skill-17"},
            {"job-07","skill-10"},{"job-07","skill-05"},{"job-07","skill-14"},
            {"job-08","skill-11"},{"job-08","skill-06"},{"job-08","skill-18"},{"job-08","skill-09"},{"job-08","skill-07"},
            {"job-09","skill-13"},{"job-09","skill-09"},{"job-09","skill-07"},{"job-09","skill-12"},{"job-09","skill-17"},
            {"job-10","skill-01"},{"job-10","skill-03"},{"job-10","skill-08"},
            {"job-11","skill-16"},{"job-11","skill-01"},{"job-11","skill-02"},
            {"job-12","skill-05"},{"job-12","skill-04"},{"job-12","skill-10"},{"job-12","skill-14"}
        };
        for (String[] pair : pairs) {
            String q = "MATCH (j:Job {id: '" + pair[0] + "'}), (sk:Skill {id: '" + pair[1] + "'}) MERGE (j)-[:REQUIRES_SKILL]->(sk)";
            session.executeWriteWithoutResult(tx -> tx.run(q));
        }
    }

    private void seedMentors(Session session) {
        log.info("Seeding mentors...");
        String[] mentors = {
            "MERGE (m:Mentor {id: 'mentor-01'}) SET m.name = 'Rajan Krishnamurthy', m.designation = 'Principal Engineer', m.company = 'Infosys Technologies'",
            "MERGE (m:Mentor {id: 'mentor-02'}) SET m.name = 'Priya Nair', m.designation = 'Engineering Manager', m.company = 'Flipkart'",
            "MERGE (m:Mentor {id: 'mentor-03'}) SET m.name = 'Arjun Menon', m.designation = 'Senior Data Scientist', m.company = 'Amazon Web Services'",
            "MERGE (m:Mentor {id: 'mentor-04'}) SET m.name = 'Sneha Reddy', m.designation = 'DevOps Lead', m.company = 'Swiggy'",
            "MERGE (m:Mentor {id: 'mentor-05'}) SET m.name = 'Vikram Shetty', m.designation = 'CTO', m.company = 'Zerodha'",
            "MERGE (m:Mentor {id: 'mentor-06'}) SET m.name = 'Ananya Iyer', m.designation = 'Product Engineering Manager', m.company = 'Freshworks'"
        };
        for (String q : mentors) session.executeWriteWithoutResult(tx -> tx.run(q));
    }

    private void seedMentorWorksAt(Session session) {
        log.info("Seeding Mentor WORKS_AT Company...");
        String[][] pairs = {{"mentor-01","company-01"},{"mentor-02","company-02"},
                            {"mentor-03","company-06"},{"mentor-04","company-04"},
                            {"mentor-05","company-03"},{"mentor-06","company-07"}};
        for (String[] pair : pairs) {
            String q = "MATCH (m:Mentor {id: '" + pair[0] + "'}), (co:Company {id: '" + pair[1] + "'}) MERGE (m)-[:WORKS_AT]->(co)";
            session.executeWriteWithoutResult(tx -> tx.run(q));
        }
    }

    private void seedStudents(Session session) {
        log.info("Seeding students...");
        String[] students = {
            "MERGE (s:Student {id: 'student-01'}) SET s.name = 'Deepika Sharma', s.email = 'deepika.sharma@example.com', s.college = 'IIT Hyderabad', s.branch = 'Computer Science', s.graduationYear = 2025, s.location = 'Hyderabad'",
            "MERGE (s:Student {id: 'student-02'}) SET s.name = 'Arjun Patel', s.email = 'arjun.patel@example.com', s.college = 'NIT Trichy', s.branch = 'Information Technology', s.graduationYear = 2025, s.location = 'Chennai'",
            "MERGE (s:Student {id: 'student-03'}) SET s.name = 'Kavya Reddy', s.email = 'kavya.reddy@example.com', s.college = 'BITS Pilani', s.branch = 'Computer Science', s.graduationYear = 2026, s.location = 'Pilani'",
            "MERGE (s:Student {id: 'student-04'}) SET s.name = 'Rahul Menon', s.email = 'rahul.menon@example.com', s.college = 'VIT Vellore', s.branch = 'Electronics and CS', s.graduationYear = 2025, s.location = 'Vellore'",
            "MERGE (s:Student {id: 'student-05'}) SET s.name = 'Ananya Singh', s.email = 'ananya.singh@example.com', s.college = 'IIT Bombay', s.branch = 'Data Science', s.graduationYear = 2025, s.location = 'Mumbai'",
            "MERGE (s:Student {id: 'student-06'}) SET s.name = 'Siddharth Kumar', s.email = 'siddharth.kumar@example.com', s.college = 'IIIT Bangalore', s.branch = 'Computer Science', s.graduationYear = 2026, s.location = 'Bengaluru'",
            "MERGE (s:Student {id: 'student-07'}) SET s.name = 'Priyanka Nair', s.email = 'priyanka.nair@example.com', s.college = 'NIT Calicut', s.branch = 'Computer Science', s.graduationYear = 2025, s.location = 'Kozhikode'",
            "MERGE (s:Student {id: 'student-08'}) SET s.name = 'Vikash Gupta', s.email = 'vikash.gupta@example.com', s.college = 'DTU Delhi', s.branch = 'Software Engineering', s.graduationYear = 2026, s.location = 'Delhi'",
            "MERGE (s:Student {id: 'student-09'}) SET s.name = 'Riya Joshi', s.email = 'riya.joshi@example.com', s.college = 'Pune University', s.branch = 'Computer Engineering', s.graduationYear = 2025, s.location = 'Pune'",
            "MERGE (s:Student {id: 'student-10'}) SET s.name = 'Karthik Iyer', s.email = 'karthik.iyer@example.com', s.college = 'SRM University', s.branch = 'Information Technology', s.graduationYear = 2026, s.location = 'Chennai'",
            "MERGE (s:Student {id: 'student-11'}) SET s.name = 'Meera Krishnan', s.email = 'meera.krishnan@example.com', s.college = 'Anna University', s.branch = 'Computer Science', s.graduationYear = 2025, s.location = 'Chennai'"
        };
        for (String q : students) session.executeWriteWithoutResult(tx -> tx.run(q));
    }

    private void seedStudentHasSkill(Session session) {
        log.info("Seeding Student HAS_SKILL...");
        String[][] pairs = {
            {"student-01","skill-01"},{"student-01","skill-02"},{"student-01","skill-03"},{"student-01","skill-08"},
            {"student-02","skill-01"},{"student-02","skill-04"},{"student-02","skill-05"},{"student-02","skill-08"},{"student-02","skill-03"},
            {"student-03","skill-06"},{"student-03","skill-11"},{"student-03","skill-18"},{"student-03","skill-08"},
            {"student-04","skill-07"},{"student-04","skill-08"},{"student-04","skill-09"},
            {"student-05","skill-06"},{"student-05","skill-11"},{"student-05","skill-18"},{"student-05","skill-03"},{"student-05","skill-09"},
            {"student-06","skill-09"},{"student-06","skill-13"},{"student-06","skill-07"},{"student-06","skill-08"},{"student-06","skill-12"},
            {"student-07","skill-04"},{"student-07","skill-05"},{"student-07","skill-15"},{"student-07","skill-08"},
            {"student-08","skill-10"},{"student-08","skill-05"},{"student-08","skill-14"},{"student-08","skill-08"},
            {"student-09","skill-01"},{"student-09","skill-03"},{"student-09","skill-08"},
            {"student-10","skill-01"},{"student-10","skill-16"},{"student-10","skill-08"},
            {"student-11","skill-05"},{"student-11","skill-04"},{"student-11","skill-10"},{"student-11","skill-14"}
        };
        for (String[] pair : pairs) {
            String q = "MATCH (s:Student {id: '" + pair[0] + "'}), (sk:Skill {id: '" + pair[1] + "'}) MERGE (s)-[:HAS_SKILL]->(sk)";
            session.executeWriteWithoutResult(tx -> tx.run(q));
        }
    }

    private void seedStudentEnrolledIn(Session session) {
        log.info("Seeding Student ENROLLED_IN Course...");
        String[][] pairs = {
            {"student-01","course-01"},{"student-01","course-08"},
            {"student-02","course-02"},{"student-02","course-09"},
            {"student-03","course-05"},{"student-03","course-06"},
            {"student-04","course-04"},{"student-04","course-03"},
            {"student-05","course-05"},
            {"student-06","course-03"},
            {"student-07","course-02"},{"student-07","course-08"},
            {"student-08","course-09"},
            {"student-09","course-01"},
            {"student-10","course-10"},
            {"student-11","course-09"}
        };
        for (String[] pair : pairs) {
            String q = "MATCH (s:Student {id: '" + pair[0] + "'}), (c:Course {id: '" + pair[1] + "'}) MERGE (s)-[:ENROLLED_IN]->(c)";
            session.executeWriteWithoutResult(tx -> tx.run(q));
        }
    }

    private void seedStudentMentoredBy(Session session) {
        log.info("Seeding Student MENTORED_BY Mentor...");
        String[][] pairs = {
            {"student-01","mentor-01"},{"student-02","mentor-02"},{"student-03","mentor-03"},
            {"student-04","mentor-04"},{"student-05","mentor-03"},{"student-06","mentor-04"},
            {"student-07","mentor-02"},{"student-08","mentor-06"},{"student-09","mentor-01"},
            {"student-10","mentor-05"},{"student-11","mentor-06"}
        };
        for (String[] pair : pairs) {
            String q = "MATCH (s:Student {id: '" + pair[0] + "'}), (m:Mentor {id: '" + pair[1] + "'}) MERGE (s)-[:MENTORED_BY]->(m)";
            session.executeWriteWithoutResult(tx -> tx.run(q));
        }
    }

    private void seedStudentFollows(Session session) {
        log.info("Seeding Student FOLLOWS Student...");
        String[][] pairs = {
            {"student-01","student-02"},{"student-01","student-05"},{"student-01","student-06"},
            {"student-02","student-01"},{"student-02","student-07"},
            {"student-03","student-05"},
            {"student-04","student-06"},{"student-04","student-03"},
            {"student-05","student-03"},
            {"student-06","student-04"},
            {"student-07","student-11"},{"student-08","student-11"},
            {"student-09","student-01"},{"student-10","student-09"},{"student-11","student-08"}
        };
        for (String[] pair : pairs) {
            String q = "MATCH (s1:Student {id: '" + pair[0] + "'}), (s2:Student {id: '" + pair[1] + "'}) MERGE (s1)-[:FOLLOWS]->(s2)";
            session.executeWriteWithoutResult(tx -> tx.run(q));
        }
    }

    private void seedStudentInterestedIn(Session session) {
        log.info("Seeding Student INTERESTED_IN Job...");
        String[][] pairs = {
            {"student-01","job-01"},{"student-01","job-02"},
            {"student-02","job-02"},
            {"student-03","job-03"},{"student-03","job-08"},
            {"student-04","job-05"},
            {"student-05","job-08"},
            {"student-06","job-06"},
            {"student-07","job-04"},{"student-07","job-12"},
            {"student-08","job-07"},
            {"student-09","job-10"},
            {"student-10","job-11"},
            {"student-11","job-12"}
        };
        for (String[] pair : pairs) {
            String q = "MATCH (s:Student {id: '" + pair[0] + "'}), (j:Job {id: '" + pair[1] + "'}) MERGE (s)-[:INTERESTED_IN]->(j)";
            session.executeWriteWithoutResult(tx -> tx.run(q));
        }
    }
}
