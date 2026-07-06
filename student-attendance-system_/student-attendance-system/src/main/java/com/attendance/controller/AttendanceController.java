package com.attendance.controller;

import com.attendance.entity.AttendanceStatus;
import com.attendance.service.AttendanceService;
import com.attendance.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final StudentService studentService;

    public AttendanceController(AttendanceService attendanceService, StudentService studentService) {
        this.attendanceService = attendanceService;
        this.studentService = studentService;
    }

    @GetMapping("/mark")
    public String markForm(@RequestParam(required = false) String date, Model model) {
        LocalDate selectedDate = (date != null && !date.isBlank()) ? LocalDate.parse(date) : LocalDate.now();
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("statuses", AttendanceStatus.values());
        return "attendance/mark";
    }

    @PostMapping("/mark")
    public String markSubmit(@RequestParam String attendanceDate,
                              @RequestParam Map<String, String> allParams,
                              RedirectAttributes redirectAttributes) {
        LocalDate date = LocalDate.parse(attendanceDate);

        // Form fields are named status_<studentId>=PRESENT|ABSENT|LATE
        Map<Long, AttendanceStatus> statusMap = new HashMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("status_")) {
                Long studentId = Long.parseLong(entry.getKey().substring("status_".length()));
                statusMap.put(studentId, AttendanceStatus.valueOf(entry.getValue()));
            }
        }

        attendanceService.markBulkAttendance(statusMap, date);
        redirectAttributes.addFlashAttribute("message", "Attendance saved for " + date);
        return "redirect:/attendance/mark?date=" + date;
    }

    @GetMapping("/history/{studentId}")
    public String history(@PathVariable Long studentId, Model model) {
        model.addAttribute("student", studentService.getStudentById(studentId));
        model.addAttribute("records", attendanceService.getHistoryForStudent(studentId));
        return "attendance/history";
    }

    @GetMapping("/monthly-report")
    public String monthlyReportForm(Model model) {
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("currentYear", YearMonth.now().getYear());
        model.addAttribute("currentMonth", YearMonth.now().getMonthValue());
        return "attendance/monthly-report";
    }

    @GetMapping("/monthly-report/result")
    public String monthlyReportResult(@RequestParam Long studentId,
                                       @RequestParam int year,
                                       @RequestParam int month,
                                       Model model) {
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("currentYear", year);
        model.addAttribute("currentMonth", month);

        model.addAttribute("student", studentService.getStudentById(studentId));
        model.addAttribute("year", year);
        model.addAttribute("month", month);
        model.addAttribute("percentage", attendanceService.getMonthlyPercentage(studentId, year, month));
        return "attendance/monthly-report";
    }
}
