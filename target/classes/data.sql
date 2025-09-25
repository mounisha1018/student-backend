-- Students
INSERT INTO students (id, name, roll_no, class_name) VALUES
(1, 'Alice Johnson', 'R001', '10-A'),
(2, 'Bob Smith', 'R002', '10-A'),
(3, 'Charlie Roy', 'R003', '10-B');

-- Reports
INSERT INTO reports (id, created_at, grades_json, remarks, student_id, term) VALUES
(1, CURRENT_TIMESTAMP(), '{"Math":"A","Science":"B+"}', 'Good work', 1, 'Term 1'),
(2, CURRENT_TIMESTAMP(), '{"Math":"B","Science":"B"}', 'Needs improvement in Math', 2, 'Term 1');

-- Attendance
INSERT INTO attendance (id, date, status, student_id) VALUES
(1, '2025-09-01', 'present', 1),
(2, '2025-09-02', 'absent', 1),
(3, '2025-09-01', 'present', 2);
