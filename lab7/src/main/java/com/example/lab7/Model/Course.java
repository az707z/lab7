package com.example.lab7.Model;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class Course {

    @NotBlank(message = "Course ID should not be Empty")
    private String id;

    @NotBlank(message = "Course name should not be Empty")
    private String name;

    @NotNull(message = "Absence limit should not be Empty")
    @PositiveOrZero
    @Max(value = 100, message = "Absence limit cannot exceed 100")
    private Integer absenceLimit = 25;
}
