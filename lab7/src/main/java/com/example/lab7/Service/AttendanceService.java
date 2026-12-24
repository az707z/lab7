package com.example.lab7.Service;

import com.example.lab7.Model.Attendance;
import com.example.lab7.Model.Course;
import com.example.lab7.Model.Student;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;

@Service
public class AttendanceService {

    private final ArrayList<Attendance> attendances = new ArrayList<>();
    private int nextId = 1;

    public ArrayList<Attendance> getAllAttendance() {
        return attendances;
    }

    public Attendance addAttendance(Attendance attendance) {
        if (getAttendanceById(attendance.getId()) != null || isDuplicate(attendance)) {
            return null;
        }
        attendances.add(attendance);
        return attendance;
    }

    public Attendance updateAttendance(Attendance attendance, String id) {
        if (!attendance.getId().equals(id) || isDuplicate(attendance)) {
            return null;
        }
        for (int i = 0; i < attendances.size(); i++) {
            if (attendances.get(i).getId().equals(id)) {
                attendances.set(i, attendance);
                return attendance;
            }
        }
        return null;
    }

    public Attendance deleteAttendance(String id) {
        for (int i = 0; i < attendances.size(); i++) {
            if (attendances.get(i).getId().equals(id)) {
                return attendances.remove(i);
            }
        }
        return null;
    }

    public Attendance markPresent(String studentId, String courseId) {
        while (getAttendanceById("P" + nextId) != null) {
            nextId++;
        }
        String id = "P" + nextId;
        nextId++;
        Attendance attendance = new Attendance(id, studentId, courseId, LocalDate.now(), "present");
        return addAttendance(attendance);
    }

    public Double getAbsencePercentage(String studentId, String courseId) {
        int total = 0;
        int absent = 0;
        for (Attendance a : attendances) {
            if (a.getStudentId().equals(studentId) && a.getCourseId().equals(courseId)) {
                total++;
                if (a.getStatus().equalsIgnoreCase("absent")) {
                    absent++;
                }
            }
        }
        if (total == 0) {
            return null;
        }
        return absent * 100.0 / total;
    }

    public ArrayList<Student> getBarredStudents(Course course, ArrayList<Student> students) {
        ArrayList<Student> barred = new ArrayList<>();
        for (Student student : students) {
            Double percentage = getAbsencePercentage(student.getId(), course.getId());
            if (percentage != null && percentage > course.getAbsenceLimit()) {
                barred.add(student);
            }
        }
        return barred;
    }

    public ArrayList<Student> getPresentStudents(String courseId, LocalDate date, ArrayList<Student> students) {
        ArrayList<Student> present = new ArrayList<>();
        for (Student student : students) {
            if (isPresent(student.getId(), courseId, date)) {
                present.add(student);
            }
        }
        return present;
    }

    public boolean isPresent(String studentId, String courseId, LocalDate date) {
        Attendance record = getDailyRecord(studentId, courseId, date);
        return record != null && record.getStatus().equalsIgnoreCase("present");
    }

    private Attendance getDailyRecord(String studentId, String courseId, LocalDate date) {
        for (Attendance a : attendances) {
            if (a.getStudentId().equals(studentId) && a.getCourseId().equals(courseId)
                    && a.getDate().equals(date)) {
                return a;
            }
        }
        return null;
    }

    private Attendance getAttendanceById(String id) {
        for (Attendance a : attendances) {
            if (a.getId().equals(id)) {
                return a;
            }
        }
        return null;
    }

    private boolean isDuplicate(Attendance attendance) {
        Attendance record = getDailyRecord(attendance.getStudentId(), attendance.getCourseId(), attendance.getDate());
        return record != null && !record.getId().equals(attendance.getId());
    }
}
