package com.example.lab7.Controller;

import com.example.lab7.Api.ApiResponse;
import com.example.lab7.Model.Course;
import com.example.lab7.Model.Student;
import com.example.lab7.Service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllStudents() {
        ArrayList<Student> students = studentService.getAllStudents();
        return ResponseEntity.status(200).body(students);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addStudent(@RequestBody @Valid Student student, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        if (studentService.getStudentById(student.getId()) != null) {
            return ResponseEntity.status(400).body(new ApiResponse("Student ID already exists"));
        }
        studentService.addStudent(student);
        return ResponseEntity.status(200).body(new ApiResponse("Student added"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable String id,
                                          @RequestBody @Valid Student student, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        if (!id.equals(student.getId())) {
            return ResponseEntity.status(400).body(new ApiResponse("IDs must match"));
        }
        Student updatedStudent = studentService.updateStudent(student, id);
        if (updatedStudent != null) {
            return ResponseEntity.status(200).body(new ApiResponse("Student updated"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Student not found"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable String id) {
        if (studentService.getStudentById(id) == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Student not found"));
        }
        Student deletedStudent = studentService.deleteStudent(id);
        if (deletedStudent != null) {
            return ResponseEntity.status(200).body(new ApiResponse("Student deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Delete this student's attendance records first"));
    }

    @GetMapping("/monthly-absences/{studentId}/{year}/{month}")
    public ResponseEntity<?> getMonthlyAbsences(@PathVariable String studentId,
                                               @PathVariable int year, @PathVariable int month) {
        Integer count = studentService.getMonthlyAbsences(studentId, year, month);
        if (count == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Check the student ID, year and month"));
        }
        return ResponseEntity.status(200).body(count);
    }

    @GetMapping("/present-today/{studentId}/{courseId}")
    public ResponseEntity<?> isPresentToday(@PathVariable String studentId, @PathVariable String courseId) {
        Boolean present = studentService.isPresentToday(studentId, courseId);
        if (present == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Student or course not found"));
        }
        return ResponseEntity.status(200).body(present);
    }

    @GetMapping("/perfect-courses/{studentId}")
    public ResponseEntity<?> getPerfectCourses(@PathVariable String studentId) {
        ArrayList<Course> courses = studentService.getPerfectCourses(studentId);
        if (courses == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Student not found"));
        }
        return ResponseEntity.status(200).body(courses);
    }

    @GetMapping("/can-miss-next/{studentId}/{courseId}")
    public ResponseEntity<?> canMissNextClass(@PathVariable String studentId, @PathVariable String courseId) {
        Boolean allowed = studentService.canMissNextClass(studentId, courseId);
        if (allowed == null) {
            return ResponseEntity.status(400).body(new ApiResponse("No attendance records for this student and course"));
        }
        return ResponseEntity.status(200).body(allowed);
    }
}
