package com.wexa.careernetwork.service;

import com.wexa.careernetwork.exception.NotFoundException;
import com.wexa.careernetwork.model.Student;
import com.wexa.careernetwork.repository.CourseRepository;
import com.wexa.careernetwork.repository.SkillRepository;
import com.wexa.careernetwork.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for StudentService.
 * Uses Mockito to mock the repository layer — no real database required.
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private StudentService studentService;

    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        sampleStudent = Student.builder()
                .id("student-01")
                .name("Deepika Sharma")
                .email("deepika@example.com")
                .college("IIT Hyderabad")
                .branch("Computer Science")
                .graduationYear(2025)
                .location("Hyderabad")
                .build();
    }

    @Test
    @DisplayName("getStudentById returns student when found")
    void getStudentById_found() {
        when(studentRepository.findById("student-01")).thenReturn(Optional.of(sampleStudent));

        Student result = studentService.getStudentById("student-01");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("student-01");
        assertThat(result.getName()).isEqualTo("Deepika Sharma");
    }

    @Test
    @DisplayName("getStudentById throws NotFoundException when not found")
    void getStudentById_notFound() {
        when(studentRepository.findById("bad-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById("bad-id"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("bad-id");
    }

    @Test
    @DisplayName("getStudentById throws IllegalArgumentException for blank ID")
    void getStudentById_blankId() {
        assertThatThrownBy(() -> studentService.getStudentById(""))
                .isInstanceOf(java.lang.IllegalArgumentException.class);

        assertThatThrownBy(() -> studentService.getStudentById(null))
                .isInstanceOf(java.lang.IllegalArgumentException.class);
    }

    @Test
    @DisplayName("getAllStudents returns list")
    void getAllStudents() {
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent));

        List<Student> students = studentService.getAllStudents();

        assertThat(students).hasSize(1);
        assertThat(students.get(0).getName()).isEqualTo("Deepika Sharma");
    }

    @Test
    @DisplayName("searchStudents with null/blank returns all")
    void searchStudents_blank_returnsAll() {
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent));

        List<Student> results = studentService.searchStudents(null);
        assertThat(results).hasSize(1);

        results = studentService.searchStudents("  ");
        assertThat(results).hasSize(1);
    }

    @Test
    @DisplayName("searchStudents with query calls searchByName")
    void searchStudents_withQuery() {
        when(studentRepository.searchByName("Deepika")).thenReturn(List.of(sampleStudent));

        List<Student> results = studentService.searchStudents("Deepika");
        assertThat(results).hasSize(1);
        verify(studentRepository).searchByName("Deepika");
    }

    @Test
    @DisplayName("getStudentSkills verifies student exists before fetching skills")
    void getStudentSkills_studentMustExist() {
        when(studentRepository.findById("bad-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentSkills("bad-id"))
                .isInstanceOf(NotFoundException.class);

        verify(skillRepository, never()).findSkillsByStudent(any());
    }
}
