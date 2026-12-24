package com.example.lab7.Model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class Attendance {

    @NotBlank(message = "Attendance ID should not be empty")
    private String id;

    @NotBlank(message = "Student ID should not be empty")
    private String studentId;

    @NotBlank(message = "Course ID should not be empty")
    private String courseId;

    @NotNull(message = "Date is should not be empty")
    @PastOrPresent(message = "Date cannot be in the future")
    private LocalDate date;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "(?i)present|absent", message = "Status must be present or absent")
    private String status;
}
