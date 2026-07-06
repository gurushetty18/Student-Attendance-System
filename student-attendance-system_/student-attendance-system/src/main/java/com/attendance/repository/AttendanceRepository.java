package com.attendance.repository;

import com.attendance.entity.Attendance;
import com.attendance.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByStudentOrderByAttendanceDateDesc(Student student);

    Optional<Attendance> findByStudentAndAttendanceDate(Student student, LocalDate attendanceDate);

    List<Attendance> findByStudentAndAttendanceDateBetween(Student student, LocalDate start, LocalDate end);

    List<Attendance> findByAttendanceDate(LocalDate attendanceDate);
}
