package com.educore.student;

import com.educore.student.dto.StudentRequest;
import com.educore.student.dto.StudentResponse;
import com.educore.student.model.Student;
import com.educore.student.repository.StudentRepository;
import com.educore.student.service.StudentService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentServiceTest {

    private StudentRepository repository;
    private StudentService service;
    private StudentRequest request;
    private Student student;

    @BeforeEach
    void setUp() {
        repository = mock(StudentRepository.class);
        service = new StudentService(repository);

        request = new StudentRequest(
            "ST001",
            "Test",
            "Student",
            "student@example.com",
            "Software Engineering"
        );

        student = new Student();
        student.setStudentNumber("ST001");
        student.setFirstName("Test");
        student.setLastName("Student");
        student.setEmail("student@example.com");
        student.setCourse("Software Engineering");
    }

    @Test
    void shouldCreateStudent() {
        when(repository.saveAndFlush(any(Student.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        StudentResponse result = service.create(request);

        assertEquals("ST001", result.studentNumber());
        assertEquals("student@example.com", result.email());

        verify(repository).saveAndFlush(any(Student.class));
    }

    @Test
    void shouldReturnAllStudents() {
        when(repository.findAll()).thenReturn(List.of(student));

        List<StudentResponse> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals("ST001", result.get(0).studentNumber());
    }

    @Test
    void shouldFindStudentById() {
        when(repository.findById(1L))
            .thenReturn(Optional.of(student));

        StudentResponse result = service.findById(1L);

        assertEquals("ST001", result.studentNumber());
    }

    @Test
    void shouldRejectDuplicateEmail() {
        when(repository.existsByEmail(request.email()))
            .thenReturn(true);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.create(request)
        );

        assertEquals(409, exception.getStatusCode().value());

        verify(repository, never())
            .saveAndFlush(any(Student.class));
    }

    @Test
    void shouldUpdateStudent() {
        when(repository.findById(1L))
            .thenReturn(Optional.of(student));

        when(repository.saveAndFlush(any(Student.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        StudentRequest updated = new StudentRequest(
            "ST001",
            "Updated",
            "Student",
            "student@example.com",
            "Cloud Computing"
        );

        StudentResponse result = service.update(1L, updated);

        assertEquals("Updated", result.firstName());
        assertEquals("Cloud Computing", result.course());
    }

    @Test
    void shouldDeleteStudent() {
        when(repository.findById(1L))
            .thenReturn(Optional.of(student));

        service.delete(1L);

        verify(repository).delete(student);
    }

    @Test
    void shouldReturnNotFound() {
        when(repository.findById(99L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.findById(99L)
        );

        assertEquals(404, exception.getStatusCode().value());
    }
}
