package com.attendance.service;

import com.attendance.entity.Attendance;
import com.attendance.entity.AttendanceStatus;
import com.attendance.entity.Student;
import com.attendance.repository.AttendanceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentService studentService;

    public AttendanceService(AttendanceRepository attendanceRepository, StudentService studentService) {
        this.attendanceRepository = attendanceRepository;
        this.studentService = studentService;
    }

    /**
     * Marks (or updates, if already marked) attendance for one student on one date.
     */
    public void markAttendance(Long studentId, LocalDate date, AttendanceStatus status) {
        Student student = studentService.getStudentById(studentId);
        Attendance attendance = attendanceRepository
                .findByStudentAndAttendanceDate(student, date)
                .orElse(new Attendance());
        attendance.setStudent(student);
        attendance.setAttendanceDate(date);
        attendance.setStatus(status);
        attendanceRepository.save(attendance);
    }

    /**
     * Marks attendance for an entire class in one go (studentId -> status).
     */
    public void markBulkAttendance(Map<Long, AttendanceStatus> studentStatusMap, LocalDate date) {
        studentStatusMap.forEach((studentId, status) -> markAttendance(studentId, date, status));
    }

    public List<Attendance> getHistoryForStudent(Long studentId) {
        Student student = studentService.getStudentById(studentId);
        return attendanceRepository.findByStudentOrderByAttendanceDateDesc(student);
    }

    /**
     * Percentage = (days marked PRESENT / total days marked) * 100 for the given month.
     * Returns 0.0 if no attendance was recorded that month.
     */
    public double getMonthlyPercentage(Long studentId, int year, int month) {
        Student student = studentService.getStudentById(studentId);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        List<Attendance> records = attendanceRepository.findByStudentAndAttendanceDateBetween(student, start, end);
        if (records.isEmpty()) {
            return 0.0;
        }

        long presentCount = records.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();

        return (presentCount * 100.0) / records.size();
    }

    public List<Attendance> getRecordsForDate(LocalDate date) {
        return attendanceRepository.findByAttendanceDate(date);
    }
}
