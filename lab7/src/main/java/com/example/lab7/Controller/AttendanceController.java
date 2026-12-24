package com.example.lab7.Controller;

import com.example.lab7.Api.ApiResponse;
import com.example.lab7.Model.Attendance;
import com.example.lab7.Model.Course;
import com.example.lab7.Model.Student;
import com.example.lab7.Service.AttendanceService;
import com.example.lab7.Service.CourseService;
import com.example.lab7.Service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final StudentService studentService;
    private final CourseService courseService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllAttendance() {
        ArrayList<Attendance> records = attendanceService.getAllAttendance();
        return ResponseEntity.status(200).body(records);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addAttendance(@RequestBody @Valid Attendance attendance, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        if (!validIds(attendance.getStudentId(), attendance.getCourseId())) {
            return ResponseEntity.status(400).body(new ApiResponse("Student or course not found"));
        }
        Attendance added = attendanceService.addAttendance(attendance);
        if (added != null) {
            return ResponseEntity.status(200).body(new ApiResponse("Attendance added"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Duplicate attendance ID or day"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateAttendance(@PathVariable String id,
                                             @RequestBody @Valid Attendance attendance, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        if (!id.equals(attendance.getId())) {
            return ResponseEntity.status(400).body(new ApiResponse("IDs must match"));
        }

        if (!validIds(attendance.getStudentId(), attendance.getCourseId())) {
            return ResponseEntity.status(400).body(new ApiResponse("Student or course not found"));
        }
        Attendance updated = attendanceService.updateAttendance(attendance, id);
        if (updated != null) {
            return ResponseEntity.status(200).body(new ApiResponse("Attendance updated"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Record not found or duplicate attendance"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteAttendance(@PathVariable String id) {
        Attendance deleted = attendanceService.deleteAttendance(id);
        if (deleted != null) {
            return ResponseEntity.status(200).body(new ApiResponse("Attendance deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Attendance not found"));
    }

    @PostMapping("/mark-present/{studentId}/{courseId}")
    public ResponseEntity<?> markPresent(@PathVariable String studentId, @PathVariable String courseId) {
        if (!validIds(studentId, courseId)) {
            return ResponseEntity.status(400).body(new ApiResponse("Student or course not found"));
        }
        Attendance attendance = attendanceService.markPresent(studentId, courseId);
        if (attendance != null) {
            return ResponseEntity.status(200).body(attendance);
        }
        return ResponseEntity.status(400).body(new ApiResponse("Attendance already recorded today"));
    }

    @GetMapping("/absence-percentage/{studentId}/{courseId}")
    public ResponseEntity<?> getAbsencePercentage(@PathVariable String studentId, @PathVariable String courseId) {
        Double percentage = attendanceService.getAbsencePercentage(studentId, courseId);
        if (percentage != null) {
            return ResponseEntity.status(200).body(percentage);
        }
        return ResponseEntity.status(400).body(new ApiResponse("No attendance records for this student and course"));
    }

    @GetMapping("/barred/{courseId}")
    public ResponseEntity<?> getBarredStudents(@PathVariable String courseId) {
        Course course = courseService.getCourseById(courseId);
        if (course == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Course not found"));
        }
        ArrayList<Student> students = studentService.getAllStudents();
        ArrayList<Student> barred = attendanceService.getBarredStudents(course, students);
        return ResponseEntity.status(200).body(barred);
    }

    @GetMapping("/present/{courseId}/{date}")
    public ResponseEntity<?> getPresentStudents(@PathVariable String courseId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (courseService.getCourseById(courseId) == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Course not found"));
        }
        ArrayList<Student> students = studentService.getAllStudents();
        ArrayList<Student> present = attendanceService.getPresentStudents(courseId, date, students);
        return ResponseEntity.status(200).body(present);
    }

    private boolean validIds(String studentId, String courseId) {
        Student student = studentService.getStudentById(studentId);
        Course course = courseService.getCourseById(courseId);
        return student != null && course != null;
    }
}
