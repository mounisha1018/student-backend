package com.studentreport.repo;

import com.studentreport.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    // Fetch reports by Student ID
    List<Report> findByStudentId(Long studentId);
}
