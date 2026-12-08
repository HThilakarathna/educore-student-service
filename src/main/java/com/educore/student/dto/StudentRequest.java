package com.educore.student.dto;

import jakarta.validation.constraints.*;

public record StudentRequest(

    @NotBlank @Size(max = 255)
    String studentNumber,

    @NotBlank @Size(max = 255)
    String firstName,

    @NotBlank @Size(max = 255)
    String lastName,

    @NotBlank @Email @Size(max = 255)
    String email,

    @NotBlank @Size(max = 255)
    String course

) {}
