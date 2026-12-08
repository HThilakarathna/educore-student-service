package com.educore.student.dto;

public record StudentResponse(
    Long id,
    String studentNumber,
    String firstName,
    String lastName,
    String email,
    String course
) {}
