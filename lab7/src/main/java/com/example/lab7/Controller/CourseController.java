package com.example.lab7.Controller;

import com.example.lab7.Api.ApiResponse;
import com.example.lab7.Model.Course;
import com.example.lab7.Service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllCourses() {
        ArrayList<Course> courses = courseService.getAllCourses();
        return ResponseEntity.status(200).body(courses);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addCourse(@RequestBody @Valid Course course, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        if (courseService.getCourseById(course.getId()) != null) {
            return ResponseEntity.status(400).body(new ApiResponse("Course ID already exists"));
        }
        courseService.addCourse(course);
        return ResponseEntity.status(200).body(new ApiResponse("Course added"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateCourse(@PathVariable String id,
                                          @RequestBody @Valid Course course, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        if (!id.equals(course.getId())) {
            return ResponseEntity.status(400).body(new ApiResponse("IDs must match"));
        }
        Course updatedCourse = courseService.updateCourse(course, id);
        if (updatedCourse != null) {
            return ResponseEntity.status(200).body(new ApiResponse("Course updated"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Course not found"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteCourse(@PathVariable String id) {
        if (courseService.getCourseById(id) == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Course not found"));
        }
        Course deletedCourse = courseService.deleteCourse(id);
        if (deletedCourse != null) {
            return ResponseEntity.status(200).body(new ApiResponse("Course deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Delete this course's attendance records first"));
    }

    @GetMapping("/attendance-rate/{courseId}")
    public ResponseEntity<?> getAttendanceRate(@PathVariable String courseId) {
        Double rate = courseService.getAttendanceRate(courseId);
        if (rate == null) {
            return ResponseEntity.status(400).body(new ApiResponse("No attendance records for this course"));
        }
        return ResponseEntity.status(200).body(rate);
    }

    @GetMapping("/session-count/{courseId}")
    public ResponseEntity<?> countSessions(@PathVariable String courseId) {
        Integer count = courseService.countSessions(courseId);
        if (count == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Course not found"));
        }
        return ResponseEntity.status(200).body(count);
    }

    @GetMapping("/quorum/{courseId}/{date}/{minimum}")
    public ResponseEntity<?> hasQuorum(@PathVariable String courseId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, @PathVariable int minimum) {
        Boolean reached = courseService.hasQuorum(courseId, date, minimum);
        if (reached == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Check the course ID and enter a positive minimum"));
        }
        return ResponseEntity.status(200).body(reached);
    }

    @PostMapping("/adjust-limit/{courseId}/{change}")
    public ResponseEntity<?> adjustLimit(@PathVariable String courseId, @PathVariable int change) {
        Course course = courseService.adjustLimit(courseId, change);
        if (course == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Check the course ID and keep the new limit between 0 and 100"));
        }
        return ResponseEntity.status(200).body(course);
    }
}
