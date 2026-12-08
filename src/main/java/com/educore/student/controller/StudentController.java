package com.educore.student.controller;

import com.educore.student.dto.StudentRequest;
import com.educore.student.dto.StudentResponse;
import com.educore.student.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(
        @Valid @RequestBody StudentRequest request) {

        return service.create(request);
    }

    @GetMapping
    public List<StudentResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public StudentResponse findById(
        @PathVariable("id") Long id) {

        return service.findById(id);
    }

    @PutMapping("/{id}")
    public StudentResponse update(
        @PathVariable("id") Long id,
        @Valid @RequestBody StudentRequest request) {

        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}
