package com.example.lab7;

import com.example.lab7.Model.Attendance;
import com.example.lab7.Model.Course;
import com.example.lab7.Model.Student;
import com.example.lab7.Service.AttendanceService;
import com.example.lab7.Service.CourseService;
import com.example.lab7.Service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AttendanceServiceTest {

    private final AttendanceService attendance = new AttendanceService();
    private final CourseService courses = new CourseService(attendance);
    private final StudentService students = new StudentService(courses, attendance);
    private final Course course = new Course();
    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setup() {
        Student student = new Student();
        student.setId("S1");
        student.setName("Ali");
        students.addStudent(student);

        course.setId("C1");
        course.setName("Java");
        courses.addCourse(course);
    }

    @Test
    void rejectsDuplicateAttendanceEvenWithAnotherId() {
        assertFalse(students.isPresentToday("S1", "C1"));
        assertNotNull(attendance.markPresent("S1", "C1"));
        assertTrue(students.isPresentToday("S1", "C1"));
        assertNull(attendance.markPresent("S1", "C1"));
        assertNull(attendance.addAttendance(new Attendance("A1", "S1", "C1", today, "absent")));
        assertEquals(1, attendance.getAllAttendance().size());
        assertNull(students.isPresentToday("missing", "C1"));
    }

    @Test
    void onlyBarsStudentsAboveTheCourseLimit() {
        assertNull(attendance.getAbsencePercentage("S1", "C1"));
        attendance.addAttendance(new Attendance("A1", "S1", "C1", today.minusDays(3), "absent"));
        attendance.addAttendance(new Attendance("A2", "S1", "C1", today.minusDays(2), "present"));
        attendance.addAttendance(new Attendance("A3", "S1", "C1", today.minusDays(1), "present"));
        assertEquals(1, attendance.getBarredStudents(course, students.getAllStudents()).size());

        attendance.markPresent("S1", "C1");
        assertEquals(25.0, attendance.getAbsencePercentage("S1", "C1"));
        assertTrue(attendance.getBarredStudents(course, students.getAllStudents()).isEmpty());
    }

    @Test
    void updatingStatusChangesTheDailyList() {
        Attendance record = new Attendance("A1", "S1", "C1", today, "absent");
        attendance.addAttendance(record);
        assertTrue(attendance.getPresentStudents("C1", today, students.getAllStudents()).isEmpty());

        Attendance correction = new Attendance("A1", "S1", "C1", today, "present");
        assertNotNull(attendance.updateAttendance(correction, "A1"));
        assertEquals("S1", attendance.getPresentStudents("C1", today, students.getAllStudents()).get(0).getId());
        assertEquals(0.0, attendance.getAbsencePercentage("S1", "C1"));
    }

    @Test
    void studentReportsUseRecordedAttendance() {
        LocalDate date = LocalDate.of(2025, 1, 12);
        attendance.addAttendance(new Attendance("A1", "S1", "C1", date, "present"));
        attendance.addAttendance(new Attendance("A2", "S1", "C1", date.minusDays(2), "present"));
        attendance.addAttendance(new Attendance("A3", "S1", "C1", date.minusDays(1), "present"));
        assertTrue(students.canMissNextClass("S1", "C1"));
        assertEquals(1, students.getPerfectCourses("S1").size());

        attendance.addAttendance(new Attendance("A4", "S1", "C1", date.minusDays(3), "absent"));
        assertEquals(1, students.getMonthlyAbsences("S1", 2025, 1));
        assertTrue(students.getPerfectCourses("S1").isEmpty());
        assertFalse(students.canMissNextClass("S1", "C1"));
    }

    @Test
    void courseReportsCountOneSessionPerDate() {
        Student second = new Student();
        second.setId("S2");
        second.setName("Sara");
        students.addStudent(second);
        attendance.markPresent("S1", "C1");
        attendance.addAttendance(new Attendance("A2", "S2", "C1", today, "absent"));

        assertEquals(1, courses.countSessions("C1"));
        assertEquals(50.0, courses.getAttendanceRate("C1"));
        assertTrue(courses.hasQuorum("C1", today, 1));
        assertFalse(courses.hasQuorum("C1", today, 2));
        assertEquals(35, courses.adjustLimit("C1", 10).getAbsenceLimit());
        assertNull(courses.adjustLimit("C1", 66));
        assertEquals(35, courses.getCourseById("C1").getAbsenceLimit());
    }
}
