package com.example.lab7.Service;

import com.example.lab7.Model.Attendance;
import com.example.lab7.Model.Course;
import com.example.lab7.Model.Student;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final CourseService courseService;
    private final AttendanceService attendanceService;
    private final ArrayList<Student> students = new ArrayList<>();

    public ArrayList<Student> getAllStudents() {
        return students;
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public Student updateStudent(Student student, String id) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equals(id)) {
                students.set(i, student);
                return student;
            }
        }
        return null;
    }

    public Student deleteStudent(String id) {
        for (Attendance a : attendanceService.getAllAttendance()) {
            if (a.getStudentId().equals(id)) {
                return null;
            }
        }
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equals(id)) {
                return students.remove(i);
            }
        }
        return null;
    }

    public Integer getMonthlyAbsences(String studentId, int year, int month) {
        if (getStudentById(studentId) == null || year < 1 || year > 9999 || month < 1 || month > 12) {
            return null;
        }
        int count = 0;
        for (Attendance a : attendanceService.getAllAttendance()) {
            if (a.getStudentId().equals(studentId) && a.getStatus().equalsIgnoreCase("absent")) {
                if (a.getDate().getYear() == year && a.getDate().getMonthValue() == month) {
                    count++;
                }
            }
        }
        return count;
    }

    public Boolean isPresentToday(String studentId, String courseId) {
        if (getStudentById(studentId) == null || courseService.getCourseById(courseId) == null) {
            return null;
        }
        return attendanceService.isPresent(studentId, courseId, LocalDate.now());
    }

    public ArrayList<Course> getPerfectCourses(String studentId) {
        if (getStudentById(studentId) == null) {
            return null;
        }
        ArrayList<Course> perfect = new ArrayList<>();
        for (Course course : courseService.getAllCourses()) {
            Double percentage = attendanceService.getAbsencePercentage(studentId, course.getId());
            if (percentage != null && percentage == 0) {
                perfect.add(course);
            }
        }
        return perfect;
    }

    public Boolean canMissNextClass(String studentId, String courseId) {
        Course course = courseService.getCourseById(courseId);
        int total = 0;
        int absent = 0;
        for (Attendance a : attendanceService.getAllAttendance()) {
            if (a.getStudentId().equals(studentId) && a.getCourseId().equals(courseId)) {
                total++;
                if (a.getStatus().equalsIgnoreCase("absent")) {
                    absent++;
                }
            }
        }
        if (course == null || total == 0) {
            return null;
        }
        // Missing the next class adds one absence and one class.
        double newPercentage = (absent + 1) * 100.0 / (total + 1);
        return newPercentage <= course.getAbsenceLimit();
    }

    public Student getStudentById(String id) {
        for (Student student : students) {
            if (student.getId().equals(id)) {
                return student;
            }
        }
        return null;
    }
}
