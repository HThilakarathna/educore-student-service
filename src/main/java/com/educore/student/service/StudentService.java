package com.educore.student.service;

import com.educore.student.model.Student;
import com.educore.student.dto.StudentRequest;
import com.educore.student.dto.StudentResponse;
import com.educore.student.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public StudentResponse create(StudentRequest request) {

        if (repository.existsByEmail(request.email()) ||
            repository.existsByStudentNumber(request.studentNumber())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Student number or email already exists"
            );
        }

        Student student = new Student();
        applyRequest(student, request);

        return toResponse(repository.saveAndFlush(student));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return repository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return toResponse(getStudent(id));
    }

    public StudentResponse update(
        Long id, StudentRequest request) {

        Student student = getStudent(id);

        if ((!student.getEmail().equals(request.email())
                && repository.existsByEmail(request.email()))
            || (!student.getStudentNumber().equals(request.studentNumber())
                && repository.existsByStudentNumber(request.studentNumber()))) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Student number or email already exists"
            );
        }

        applyRequest(student, request);

        return toResponse(repository.saveAndFlush(student));
    }

    public void delete(Long id) {
        repository.delete(getStudent(id));
    }

    private Student getStudent(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Student not found"
            ));
    }

    private void applyRequest(
        Student student, StudentRequest request) {

        student.setStudentNumber(request.studentNumber());
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());
        student.setCourse(request.course());
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
            student.getId(),
            student.getStudentNumber(),
            student.getFirstName(),
            student.getLastName(),
            student.getEmail(),
            student.getCourse()
        );
    }
}
