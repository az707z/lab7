package com.example.lab7.Model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class Student {

    @NotBlank(message = "Student ID should not be Empty.")
    private String id;

    @NotBlank(message = "Student name should not be Empty.")
    private String name;
}
