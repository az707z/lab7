package com.example.lab7.Service;

import com.example.lab7.Model.Attendance;
import com.example.lab7.Model.Course;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final AttendanceService attendanceService;
    private final ArrayList<Course> courses = new ArrayList<>();

    public ArrayList<Course> getAllCourses() {
        return courses;
    }

    public void addCourse(Course course) {
        courses.add(course);
    }

    public Course updateCourse(Course course, String id) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId().equals(id)) {
                courses.set(i, course);
                return course;
            }
        }
        return null;
    }

    public Course deleteCourse(String id) {
        for (Attendance a : attendanceService.getAllAttendance()) {
            if (a.getCourseId().equals(id)) {
                return null;
            }
        }
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId().equals(id)) {
                return courses.remove(i);
            }
        }
        return null;
    }

    public Double getAttendanceRate(String courseId) {
        int total = 0;
        int present = 0;
        for (Attendance a : attendanceService.getAllAttendance()) {
            if (a.getCourseId().equals(courseId)) {
                total++;
                if (a.getStatus().equalsIgnoreCase("present")) {
                    present++;
                }
            }
        }
        if (total == 0) {
            return null;
        }
        return present * 100.0 / total;
    }

    public Integer countSessions(String courseId) {
        if (getCourseById(courseId) == null) {
            return null;
        }
        ArrayList<LocalDate> dates = new ArrayList<>();
        for (Attendance a : attendanceService.getAllAttendance()) {
            if (a.getCourseId().equals(courseId) && !dates.contains(a.getDate())) {
                dates.add(a.getDate());
            }
        }
        return dates.size();
    }

    public Boolean hasQuorum(String courseId, LocalDate date, int minimum) {
        if (getCourseById(courseId) == null || minimum < 1) {
            return null;
        }
        int present = 0;
        for (Attendance a : attendanceService.getAllAttendance()) {
            if (a.getCourseId().equals(courseId) && a.getDate().equals(date)
                    && a.getStatus().equalsIgnoreCase("present")) {
                present++;
            }
        }
        return present >= minimum;
    }

    public Course adjustLimit(String courseId, int change) {
        Course course = getCourseById(courseId);
        if (course == null || change == 0) {
            return null;
        }
        int newLimit = course.getAbsenceLimit() + change;
        if (newLimit < 0 || newLimit > 100) {
            return null;
        }
        course.setAbsenceLimit(newLimit);
        return course;
    }

    public Course getCourseById(String id) {
        for (Course course : courses) {
            if (course.getId().equals(id)) {
                return course;
            }
        }
        return null;
    }
}
