package com.example.demo.dto;


import jakarta.validation.constraints.*;

public record UserReq(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Email is required and can't be blank")
        @Email(message = "Email format is required") String email
) {}