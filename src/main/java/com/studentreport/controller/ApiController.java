package com.studentreport.controller;

import com.studentreport.model.Student;
import com.studentreport.model.Report;
import com.studentreport.model.Attendance;
import com.studentreport.repo.StudentRepository;
import com.studentreport.repo.ReportRepository;
import com.studentreport.repo.AttendanceRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ApiController {

    private final StudentRepository studentRepo;
    private final ReportRepository reportRepo;
    private final AttendanceRepository attendanceRepo;
    private final ObjectMapper mapper = new ObjectMapper();

    public ApiController(StudentRepository studentRepo, ReportRepository reportRepo, AttendanceRepository attendanceRepo) {
        this.studentRepo = studentRepo;
        this.reportRepo = reportRepo;
        this.attendanceRepo = attendanceRepo;
    }

    // ====== General Status Endpoint ======
    @GetMapping("/status")
    public String status() {
        return "Student Report API is running!";
    }

    // ================= Students =================
    @GetMapping("/students")
    public List<Student> getAllStudents() {
        return studentRepo.findAll();
    }

    @GetMapping("/students/{id}")
    public Student getStudent(@PathVariable Long id) {
        return studentRepo.findById(id).orElseThrow(() -> new RuntimeException("Student not found"));
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/students")
    public Student addStudent(@RequestBody Student student) {
        return studentRepo.save(student);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PutMapping("/students/{id}")
    public Student updateStudent(@PathVariable Long id, @RequestBody Student student) {
        Student existing = studentRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        if (student.getName() != null) existing.setName(student.getName());
        if (student.getRollNo() != null) existing.setRollNo(student.getRollNo());
        if (student.getClassName() != null) existing.setClassName(student.getClassName());
        return studentRepo.save(existing);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @DeleteMapping("/students/{id}")
    public void deleteStudent(@PathVariable Long id) {
        studentRepo.deleteById(id);
    }

    // ================= Reports =================
    @GetMapping("/reports")
    public List<Report> getAllReports() {
        return reportRepo.findAll();
    }

    @GetMapping("/reports/student/{studentId}")
    public List<Report> getReportsByStudent(@PathVariable Long studentId) {
        return reportRepo.findByStudentId(studentId);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/reports")
    public Report addReport(@RequestBody Report report) {
        if (report.getStudent() != null && report.getStudent().getId() != null) {
            Student s = studentRepo.findById(report.getStudent().getId())
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            report.setStudent(s);
        }
        return reportRepo.save(report);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PutMapping("/reports/{id}")
    public Report updateReport(@PathVariable Long id, @RequestBody Report report) {
        Report existing = reportRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        if (report.getGradesJson() != null) existing.setGradesJson(report.getGradesJson());
        if (report.getRemarks() != null) existing.setRemarks(report.getRemarks());
        if (report.getTerm() != null) existing.setTerm(report.getTerm());
        if (report.getStudent() != null && report.getStudent().getId() != null) {
            Student s = studentRepo.findById(report.getStudent().getId())
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            existing.setStudent(s);
        }

        return reportRepo.save(existing);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @DeleteMapping("/reports/{id}")
    public void deleteReport(@PathVariable Long id) {
        reportRepo.deleteById(id);
    }

    // ================= Attendance =================
    @GetMapping("/attendance")
    public List<Attendance> getAllAttendance() {
        return attendanceRepo.findAll();
    }

    @GetMapping("/attendance/student/{studentId}")
    public List<Attendance> getAttendanceByStudent(@PathVariable Long studentId) {
        return attendanceRepo.findByStudentId(studentId);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/attendance")
    public Attendance markAttendance(@RequestBody Attendance attendance) {
        if (attendance.getStudent() != null && attendance.getStudent().getId() != null) {
            Student s = studentRepo.findById(attendance.getStudent().getId())
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            attendance.setStudent(s);
        }
        return attendanceRepo.save(attendance);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PutMapping("/attendance/{id}")
    public Attendance updateAttendance(@PathVariable Long id, @RequestBody Attendance attendance) {
        Attendance existing = attendanceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));

        existing.setDate(attendance.getDate());
        existing.setStatus(attendance.getStatus());

        if (attendance.getStudent() != null && attendance.getStudent().getId() != null) {
            Student s = studentRepo.findById(attendance.getStudent().getId())
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            existing.setStudent(s);
        }

        return attendanceRepo.save(existing);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @DeleteMapping("/attendance/{id}")
    public void deleteAttendance(@PathVariable Long id) {
        attendanceRepo.deleteById(id);
    }

    // ================= Analytics =================
    @GetMapping("/analytics/average-grade/{studentId}")
    public Map<String, Object> getAverageGrade(@PathVariable Long studentId) {
        List<Report> reports = reportRepo.findByStudentId(studentId);
        double sum = 0;
        int count = 0;

        for (Report r : reports) {
            if (r.getGradesJson() == null) continue;
            try {
                Map<String, Number> grades = mapper.convertValue(r.getGradesJson(), new TypeReference<>() {});
                for (Number value : grades.values()) {
                    sum += value.doubleValue();
                    count++;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        double avg = count == 0 ? 0 : sum / count;
        return Map.of(
                "studentId", studentId,
                "averageGrade", avg,
                "reportsCount", reports.size()
        );
    }
}
