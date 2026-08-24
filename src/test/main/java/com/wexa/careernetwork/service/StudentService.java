package com.wexa.careernetwork.service;

import com.wexa.careernetwork.exception.NotFoundException;
import com.wexa.careernetwork.model.Course;
import com.wexa.careernetwork.model.Mentor;
import com.wexa.careernetwork.model.Skill;
import com.wexa.careernetwork.model.Student;
import com.wexa.careernetwork.repository.CourseRepository;
import com.wexa.careernetwork.repository.SkillRepository;
import com.wexa.careernetwork.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for student operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;
    private final SkillRepository skillRepository;
    private final CourseRepository courseRepository;

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Student> searchStudents(String query) {
        if (query == null || query.isBlank()) {
            return studentRepository.findAll();
        }
        return studentRepository.searchByName(query.trim());
    }

    public Student getStudentById(String studentId) {
        validateStudentId(studentId);
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student", studentId));
    }

    public List<Skill> getStudentSkills(String studentId) {
        validateStudentId(studentId);
        // Verify student exists first
        studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student", studentId));
        return skillRepository.findSkillsByStudent(studentId);
    }

    public List<Course> getStudentCourses(String studentId) {
        validateStudentId(studentId);
        studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student", studentId));
        return courseRepository.findCoursesByStudent(studentId);
    }

    public List<Mentor> getStudentMentors(String studentId) {
        validateStudentId(studentId);
        studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student", studentId));
        return courseRepository.findMentorsByStudent(studentId);
    }

    public List<Student> getStudentFollowers(String studentId) {
        validateStudentId(studentId);
        return studentRepository.findFollowers(studentId);
    }

    public Student createStudent(Student student, List<String> skillIds) {
        if (student.getName() == null || student.getName().isBlank()) {
            throw new IllegalArgumentException("Student name is required.");
        }
        if (student.getEmail() == null || student.getEmail().isBlank()) {
            throw new IllegalArgumentException("Student email is required.");
        }
        if (skillIds == null || skillIds.isEmpty()) {
            throw new IllegalArgumentException("At least one skill must be selected.");
        }
        return studentRepository.save(student, skillIds);
    }

    private void validateStudentId(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID must not be blank.");
        }
    }
}
